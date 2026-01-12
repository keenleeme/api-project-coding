package com.dbappsecurity.aas.module.audit.log.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSample;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSampleVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditApiSampleMapper;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * API审计日志样例服务实现类
 *
 * @author system
 * @createTime 2024/12/19 10:00:00
 */
@Slf4j
@Service
public class LogAuditApiSampleService extends ServiceImpl<LogAuditApiSampleMapper, LogAuditApiSample> {

  /**
   * 内存队列，用于存储待处理的审计日志事件 Key: apiId, Value: AuditLogEvent（只保存最早的一条）
   */
  private final ConcurrentHashMap<Long, LogAuditApiSample> apiSampleQueue = new ConcurrentHashMap<>();

  /**
   * API审计日志样例缓存，用于快速判断API是否已采样，默认50万，内存占用在40M左右
   */
  private final Cache<Long, Boolean> apiSampledCache = Caffeine.newBuilder()
      .maximumSize(500_000)
      .build();

  private final ResApiService resApiService;

  /**
   * 批量插入的条数 默认 1000 视具体环境配置调整
   */
  @Value("${log-audit-api-sample.batch-size:1000}")
  private Integer batchSize;

  public LogAuditApiSampleService(ResApiService resApiService) {
    this.resApiService = resApiService;
  }

  /**
   * 读写锁，保证队列操作的线程安全
   */
  private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

  public void addToQueue(AuditLogEvent logEvent) {
    if (logEvent == null || StrUtil.isBlank(logEvent.getApiId()) || logEvent.getAuditId() == null) {
      if (log.isDebugEnabled()) {
        log.warn("审计日志事件或apiId或auditId为空, 判断为告警日志不保存，不添加到队列");
      }
      return;
    }

    Long apiId = Long.valueOf(logEvent.getApiId());

    // 1. 检查本地缓存或数据库是否存在
    // 使用Caffeine的get方法原子性地检查和加载，避免缓存击穿
    Boolean exists = apiSampledCache.get(apiId, key -> {
      // 缓存未命中，查询数据库
      try {
        return this.baseMapper.countByApiId(key) > 0 ? Boolean.TRUE : null;
      } catch (Exception e) {
        log.warn("查询API审计日志样例是否存在失败: apiId={}", key, e);
        return null;
      }
    });

    if (exists != null) {
      if (log.isDebugEnabled()) {
        log.debug("API审计日志样例已存在（缓存或数据库），忽略: apiId={}", apiId);
      }
      return;
    }

    // 2. 转换对象（在锁外进行，减少锁持有时间）
    LogAuditApiSample logAuditApiSample = this.convertToLogAuditApiSample(logEvent);
    if (logAuditApiSample == null) {
      log.warn("审计日志事件转换成API审计日志样例报错，数据丢掉");
      return;
    }

    // 3. 加锁入队
    lock.writeLock().lock();
    try {
      // 双重检查，防止并发入队
      if (apiSampledCache.getIfPresent(apiId) != null) {
        return;
      }

      // 添加到队列
      apiSampleQueue.put(apiId, logAuditApiSample);
      // 添加到缓存，标记为已处理，防止重复入队
      apiSampledCache.put(apiId, Boolean.TRUE);
      log.debug("API审计日志样例已添加到队列，apiId: {}, auditId: {}", apiId, logEvent.getAuditId());
    } finally {
      lock.writeLock().unlock();
    }
  }

  public void batchSave(List<LogAuditApiSample> logList) {
    if (CollectionUtils.isEmpty(logList)) {
      return;
    }

    try {
      log.info("批量保存API审计日志样例，条数：{}", logList.size());
      // 批量保存改成异步插入
      this.baseMapper.batchAsyncInsert(logList);
      log.info("批量保存API审计日志样例异步入库");
    } catch (Exception e) {
      log.error("批量保存API审计日志样例失败", e);
      throw new RuntimeException("批量保存API审计日志样例失败", e);
    }
  }

  public void processQueueData() {
    List<LogAuditApiSample> logList;

    // 获取队列中的所有数据
    lock.writeLock().lock();
    try {
      if (apiSampleQueue.isEmpty()) {
        return;
      }

      logList = new ArrayList<>(apiSampleQueue.values());
      apiSampleQueue.clear();
      log.info("从队列中获取到 {} 条待处理的API审计日志样例", logList.size());
    } finally {
      lock.writeLock().unlock();
    }

    if (logList.isEmpty()) {
      return;
    }

    // 批量保存，分批次保存, 每批次处理1000条，减少单次处理数量或者处理报文长度压力
    List<List<LogAuditApiSample>> splitList = CollUtil.split(logList, batchSize);
    for (List<LogAuditApiSample> list : splitList) {
      this.batchSave(list);
    }
  }

  public int getQueueSize() {
    lock.readLock().lock();
    try {
      return apiSampleQueue.size();
    } finally {
      lock.readLock().unlock();
    }
  }

  public void clearQueue() {
    lock.writeLock().lock();
    try {
      int size = apiSampleQueue.size();
      apiSampleQueue.clear();
      log.info("队列已清空，清空前大小: {}", size);
    } finally {
      lock.writeLock().unlock();
    }
  }

  /**
   * 将AuditLogEvent转换为LogAuditApiSample
   *
   * @param event 审计日志事件
   *
   * @return LogAuditApiSample对象
   */
  private LogAuditApiSample convertToLogAuditApiSample(AuditLogEvent event) {
    if (event == null || event.getAuditId() == null) {
      log.warn("AuditLogEvent为空或AuditId为空，无法转换为LogAuditApiSample");
      return null;
    }

    LogAuditApiSample logSample = new LogAuditApiSample();

    try {
      // 使用BeanUtils复制属性
      BeanUtils.copyProperties(event, logSample);
      logSample.setAuditId(event.getAuditId())
          .setApiId(event.getApiId())
          .setAppId(String.valueOf(event.getAppId()));
      if (CollUtil.isEmpty(event.getApiType())) {
        logSample.setApiType("");
      } else {
        logSample.setApiType(CollUtil.join(event.getApiType(), ","));
      }
      logSample.setReqHeaderAll(event.getReqHeaderAll());
      logSample.setRspHeaderAll(event.getRspHeaderAll());
      logSample.setDataTagNameIdRelation(event.getDataTagNameIdRelation());
      logSample.setDataTagLevel(event.getDataTagLevel());
      logSample.setDataTagHitDetails(event.getDataTagHitDetailsMd5());
      logSample.setReqDataTagNameAll(event.getReqDataTagNameAll());
      logSample.setRspDataTagNameAll(event.getRspDataTagNameAll());
      logSample.setApiPathSegments(event.getApiPathSegments());
      return logSample;
    } catch (Exception e) {
      log.error("转换AuditLogEvent到LogAuditApiSample失败，apiId: {}", event.getApiId(), e);
      return null;
    }
  }

  /**
   * 根据apiId获取API审计日志样例
   *
   * @param apiId API ID
   *
   * @return API审计日志样例
   */
  public LogAuditApiSampleVO getAuditLogApiSample(String apiId) {
    // 判断API资源是否存在
    ResApi resApi = this.resApiService.getById(apiId);
    if (resApi == null) {
      return null;
    }
    LogAuditApiSampleVO auditLogApiSample = this.baseMapper.getAuditLogApiSample(apiId);
    // 如果没有找到API数据样例，则从审计日志中查询最近的一条审计日志并保存到数据样例
    if (auditLogApiSample == null) {
      LogAuditApiSample logAuditApiSample = this.getAuditLogApiSampleFromAuditLog(apiId);
      if (logAuditApiSample != null) {
        return this.baseMapper.getAuditLogApiSample(apiId);
      }
    }
    return auditLogApiSample;
  }

  public ReqRspResultData getReqRspResultData(String apiId) {
    LogAuditApiSampleVO auditLogApiSample = this.getAuditLogApiSample(apiId);
    if (auditLogApiSample == null) {
      return null;
    }
    return new ReqRspResultData()
        .setAuditId(auditLogApiSample.getAuditLogId())
        .setReqLine(auditLogApiSample.getReqLine())
        .setReqBody(auditLogApiSample.getReqBody())
        .setRspLine(auditLogApiSample.getRspLine())
        .setRspBody(auditLogApiSample.getRspBody())
        .setReqHeaderAll(auditLogApiSample.getReqHeaderAllStr())
        .setRspHeaderAll(auditLogApiSample.getRspHeaderAllStr());
  }

  /**
   * 根据apiId获取API审计日志样例
   *
   * @param apiId API资源ID
   *
   * @return com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSample
   *
   * @author zhen.li
   * @date 2025/9/3 16:52
   */
  private LogAuditApiSample getAuditLogApiSampleFromAuditLog(String apiId) {
    LogAuditQuery query = new LogAuditQuery();
    ApiIds2PathSegmentsConverter instance = ApiIds2PathSegmentsConverter.getInstance();
    List<ApiPathQueryCondition> apiPathQueryConditions = instance.convert(apiId);
    // 当应用合并过程中，当前API绑定的appId可能会重新生成，所以需要判断当前apiId是否可以查询app资源
    if (CollUtil.isNotEmpty(apiPathQueryConditions)) {
      ApiPathQueryCondition apiPathQueryCondition = apiPathQueryConditions.getFirst();
      AppIdQueryCondition appIdQueryCondition = apiPathQueryCondition.getAppIdQueryCondition();
      // 如果绑定不到应用资源，则直接返回null
      if (appIdQueryCondition == null) {
        return null;
      }
    }
    query.setApiPathQueryConditionList(apiPathQueryConditions);
    LogAuditApiSample logAuditApiSample = this.baseMapper.getLatestAuditLogByApiId(query);
    if (logAuditApiSample == null) {
      log.warn("未找到API ID为 {} 的审计日志", apiId);
      return null;
    }
    // 把查询到的最近一条审计日志保存到log_audit_api_sample表中
    logAuditApiSample.setApiId(apiId);
    Map<String, Integer> dataTagLevel = logAuditApiSample.getDataTagLevel();
    logAuditApiSample.setDataTagLevel(dataTagLevel);
    Map<String, String> dataTagNameIdRelation = logAuditApiSample.getDataTagNameIdRelation();
    logAuditApiSample.setDataTagNameIdRelation(dataTagNameIdRelation);
    int num = this.baseMapper.batchInsert(CollUtil.newArrayList(logAuditApiSample));
    log.debug("保存API ID为 {} 的审计日志到log_audit_api_sample表，保存条数: {}", apiId, num);
    // 保存成功后，更新redis的缓存
    if (num > 0) {
      apiSampledCache.put(Long.valueOf(apiId), Boolean.TRUE);
    }
    return logAuditApiSample;
  }

}