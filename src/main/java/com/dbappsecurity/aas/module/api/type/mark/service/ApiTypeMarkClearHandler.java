package com.dbappsecurity.aas.module.api.type.mark.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleClearEvent;
import com.dbappsecurity.aas.module.api.type.mark.entity.UrlTypeMarkRuleClearEvent;
import com.dbappsecurity.aas.module.api.type.mark.mapper.ApiTypeMarkRuleMapper;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.ReadLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.WriteLock;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * API类型打标清除历史数据处理器
 *
 * @author stream.shen
 * @ClassName ApiTypeMarkClearHistoryHandler.java
 * @createTime 2024/1/24 14:18:00
 */
@Slf4j
@Component
public class ApiTypeMarkClearHandler {

  /**
   * 需要清除历史数据的API类型打标数据缓存
   * <br>
   * key-API类型打标规则主键ID
   * value-API类型打标清除历史标记类
   */
  private final Map<String, ApiTypeMarkClearBO> apiTypeMarkClearedBOMap;

  /**
   * api同需要被清除的API类型打标数据映射延迟队列
   */
  private final DelayQueue<ApiTypeMarkClearDelayTask> apiAndNeedClearApiTypeDelayQueue;

  /**
   * url同需要被清除的url类型打标数据映射延迟队列
   */
  private final DelayQueue<ApiTypeMarkClearDelayTask> urlAndNeedClearApiTypeDelayQueue;

  private final ApiTypeMarkRuleMapper apiTypeMarkRuleMapper;

  private final ApiTypeMarkGraphHandler apiTypeMarkGraphHandler;

  /**
   * API被转成URL的对应关系缓存，记录了从哪个API ID转成了哪个URL ID
   */
  private final Cache<Long, Long> apiToUrlMapping;

  /**
   * API合并对应关系缓存，记录了从哪个API ID合并到了哪个API ID
   */
  private final Cache<Long, Long> apiIdMergeMapping;

  /**
   * URL转API的ID映射关系缓存
   */
  private final Cache<Long,Long> urlToApiMapping;

  /**
   * 当前处理器的读锁
   */
  private final ReadLock readLock;

  /**
   * 当前处理器的写锁
   */
  private final WriteLock writeLock;

  @Value("${app.api-type-mark.invalid-expired-duration:5h}")
  private Duration invalidExpiredDuration;

  @Value("${app.api-type-mark.api-type-clear-delay-task-duration:30m}")
  private Duration apiTypeClearDelayTaskDuration;

  @Value("${app.api-type-mark.clear-map-save-path}")
  private String clearMapSavePath;

  public ApiTypeMarkClearHandler(ApiTypeMarkRuleMapper apiTypeMarkRuleMapper,
      ApiTypeMarkGraphHandler apiTypeMarkGraphHandler) {
    this.apiTypeMarkRuleMapper = apiTypeMarkRuleMapper;
    this.apiTypeMarkGraphHandler = apiTypeMarkGraphHandler;
    this.apiTypeMarkClearedBOMap = new ConcurrentHashMap<>();
    ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    this.readLock = readWriteLock.readLock();
    this.writeLock = readWriteLock.writeLock();
    this.apiAndNeedClearApiTypeDelayQueue = new DelayQueue<>();
    this.urlAndNeedClearApiTypeDelayQueue =  new DelayQueue<>();
    this.urlToApiMapping = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(150L))
        .build();
    this.apiIdMergeMapping = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(150L))
        .build();
    this.apiToUrlMapping = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofMinutes(150L))
        .build();
  }

  /**
   * 项目启动
   * <br>
   * 优先加载缓存在文件中的序列化数据，反序列化生成 {@link ApiTypeMarkClearHandler#apiTypeMarkClearedBOMap}
   *
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/24 15:33
   */
  @EventListener(ApplicationStartedEvent.class)
  public void disSerializeClearedMap() {
    try {
      if (FileUtil.exist(this.clearMapSavePath)) {
        Map<String, JSONObject> jsonObjectMap = JSON.parseObject(
            FileUtil.readString(this.clearMapSavePath, StandardCharsets.UTF_8), Map.class);
        for (Entry<String, JSONObject> jsonObjectEntry : jsonObjectMap.entrySet()) {
          this.apiTypeMarkClearedBOMap.put(jsonObjectEntry.getKey()
              , jsonObjectEntry.getValue().toJavaObject(ApiTypeMarkClearBO.class));
        }
      }
    } catch (Exception e) {
      log.error("API类型打标清除历史数据处理-从文件{}反序列化apiTypeMarkClearedBOMap对象异常，文件内容为{}",
          this.clearMapSavePath
          , FileUtil.readString(this.clearMapSavePath, StandardCharsets.UTF_8), e);
    }
  }

  /**
   * 清除{@link ApiTypeMarkClearHandler#apiTypeMarkClearedBOMap}中不活跃的数据
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/24 18:29
   */
  @Scheduled(cron = "${app.api-type-mark.clear-invalid-cache-cron:0 0 0/1 * * ?}")
  public void clearInvalidCache() {
    try {
      this.acquireWriteLock();
      Iterator<ApiTypeMarkClearBO> iterator = this.apiTypeMarkClearedBOMap.values().iterator();
      long now = System.currentTimeMillis();
      while (iterator.hasNext()) {
        ApiTypeMarkClearBO bo = iterator.next();
        String dateTimeFormat = "yyyy-MM-dd HH:mm:ss";
        if (bo.getLastActiveTimestamp() != null
            && now - bo.getLastActiveTimestamp() >= this.invalidExpiredDuration.toMillis()) {
          this.apiTypeMarkClearedBOMap.remove(bo.getApiTypeMarkRuleId());
          log.info(
              "API类型打标清除历史数据处理-清除{}之前的历史打标数据“{}-{}”动作长时间没有触发，将该API类型从清除历史数据缓存中去除，最后活跃时间{}",
              LocalDateTimeUtil.format(LocalDateTimeUtil.of(bo.getClearTimestamp()), dateTimeFormat),
              bo.getApiTypeMarkRuleId(), bo.getApiTypeMarkRuleName(),
              LocalDateTimeUtil.format(LocalDateTimeUtil.of(bo.getLastActiveTimestamp()),
                  dateTimeFormat));
        } else if (bo.getLastActiveTimestamp() == null
            && now - bo.getClearTimestamp() >= this.invalidExpiredDuration.toMillis()) {
          this.apiTypeMarkClearedBOMap.remove(bo.getApiTypeMarkRuleId());
          log.info(
              "API类型打标清除历史数据处理-清除{}之前的历史打标数据“{}-{}”动作长时间没有触发，将该API类型从清除历史数据缓存中去除",
              LocalDateTimeUtil.format(LocalDateTimeUtil.of(bo.getClearTimestamp()), dateTimeFormat),
              bo.getApiTypeMarkRuleId(), bo.getApiTypeMarkRuleName());
        }
      }
      this.serializeClearedMap();
    } catch (Exception e) {
      log.error("API类型打标清除历史数据处理-定时清除apiTypeMarkClearedBOMap异常", e);
    } finally {
      this.releaseWriteLock();
    }
  }

  /**
   * 清除数据库中的API类型历史打标数据
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/29 3:10
  */
  @Scheduled(cron = "${app.api-type-mark.clear-database-history-api-type-cron:0 0/2 * * * ?}")
  public void scheduledDelayQueue(){
    try {
      this.acquireWriteLock();
      ApiTypeMarkClearDelayTask task = null;
      do{
        try {
          task = this.apiAndNeedClearApiTypeDelayQueue.poll(5,TimeUnit.SECONDS);
          if(task!=null){
            this.onRemovalApi(task.getId(),task.getTypeSet());
          }
        }catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }catch (Exception e){
          log.error("API类型打标清除历史数据处理-清除api数据库历史打标数据异常",e);
        }
      }while (task!=null);

      task = null;
      do{
        try {
          task = this.urlAndNeedClearApiTypeDelayQueue.poll(5,TimeUnit.SECONDS);
          if(task!=null){
            this.onRemovalUrl(task.getId(),task.getTypeSet());
          }
        }catch (InterruptedException e){
          Thread.currentThread().interrupt();
        }catch (Exception e){
          log.error("API类型打标清除历史数据处理-清除url数据库历史打标数据异常",e);
        }
      }while (task!=null);
    }finally {
      this.releaseWriteLock();
    }
  }

  /**
   * 程序正常停止
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/27 19:17
  */
  @Order(EventListenerOrders.CLOSE_CLEAR_HISTORY_API_TYPE)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown(){
    try {
      this.acquireWriteLock();
      log.info("API类型打标清除历史数据处理-开始处理所有缓存的需要清除的历史记录");
      Iterator<ApiTypeMarkClearDelayTask> apiIterator = this.apiAndNeedClearApiTypeDelayQueue.iterator();
      while (apiIterator.hasNext()){
        ApiTypeMarkClearDelayTask task = apiIterator.next();
        this.onRemovalApi(task.getId(),task.getTypeSet());
      }
      Iterator<ApiTypeMarkClearDelayTask> urlIterator = this.urlAndNeedClearApiTypeDelayQueue.iterator();
      while (urlIterator.hasNext()){
        ApiTypeMarkClearDelayTask task = urlIterator.next();
        this.onRemovalUrl(task.getId(),task.getTypeSet());
      }
      log.info("API类型打标清除历史数据处理-所有缓存的需要清除的历史记录处理完毕");
      this.serializeClearedMap();
    }finally {
      this.releaseWriteLock();
    }
  }

  /**
   * 监听api入库时进行API类型增量更新操作
   *
   * @param event API类型打标清理历史打标数据事件对象
   * @return void
   *
   * @author stream.shen
   * @date 2024/3/25 11:15
   */
  @EventListener(ApiTypeMarkRuleClearEvent.class)
  public void recordApiClearQueue(ApiTypeMarkRuleClearEvent event) {
    this.recordClearQueue(event.getApiTypeIdSet(), event.getApiId(), this.apiAndNeedClearApiTypeDelayQueue);
  }

  /**
   * 监听URL入库时进行URL类型增量更新操作
   *
   * @param event API类型打标清理历史打标数据事件对象
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/27 17:48
  */
  @EventListener(UrlTypeMarkRuleClearEvent.class)
  public void recordUrlClearQueue(UrlTypeMarkRuleClearEvent event){
    this.recordClearQueue(event.getUrlTypeIdSet(), event.getUrlId(), this.urlAndNeedClearApiTypeDelayQueue);
  }

  @EventListener(ResApiMergeEvent.class)
  public void onResApiMerge(ResApiMergeEvent resApiMergeEvent) {
    for (String mergedApiId : resApiMergeEvent.getMergedApiIdList()) {
      this.apiIdMergeMapping.put(Long.valueOf(mergedApiId), Long.valueOf(resApiMergeEvent.getMergeToApiId()));
    }
  }

  @EventListener(ResApiToUrlEvent.class)
  public void onResApiToUrl(ResApiToUrlEvent resApiToUrlEvent) {
    for (Entry<String, String> mappingEntry : resApiToUrlEvent.getApiUrlIdMapping().entrySet()) {
      this.apiToUrlMapping.put(Long.valueOf(mappingEntry.getKey()), Long.valueOf(mappingEntry.getValue()));
    }
  }

  @EventListener(ResUrlToApiEvent.class)
  public void onResUrlToApi(ResUrlToApiEvent resUrlToApiEvent) {
    for (Entry<String, String> urlApiEntry : resUrlToApiEvent.getUrlApiIdMapping().entrySet()) {
      this.urlToApiMapping.put(Long.valueOf(urlApiEntry.getKey()), Long.valueOf(urlApiEntry.getValue()));
    }
  }

  /**
   * 清除api中的API类型历史打标记录
   *
   * @param key api主键ID
   * @param value 需要清除的API类型集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/27 15:59
  */
  private void onRemovalApi(Long key, Set<String> value){
    if(CollectionUtil.isEmpty(value)){
      return;
    }
    long currentTimeMillis = System.currentTimeMillis();
    //直接更新数据库根据返回结果判断是否修改成功
    int updateSuccessNum = this.apiTypeMarkRuleMapper.clearHistoryApiTypeMark(key,value);
    if(updateSuccessNum == 0){
      //api可能被合并 也 可能被转换为 url
      Long urlId = this.apiToUrlMapping.getIfPresent(key);
      if(urlId != null){
        //api被转换为url
        updateSuccessNum = this.apiTypeMarkRuleMapper.clearHistoryUrlTypeMark(urlId,value);
        if(updateSuccessNum == 0){
          log.warn("API类型打标清除历史数据处理-api({})转换为url({})，但数据库中不存在该条url，忽略当前API类型 {} 的清除操作",
              key,urlId,CollectionUtil.join(value,"、"));
        }else {
          log.info("API类型打标清除历史数据处理-api({})转换为url({})，成功清除该条api中的API类型 {} 打标历史数据",
              key,urlId,CollectionUtil.join(value,"、"));
        }
      }else {
        //api可能被合并
        Long finalApiId = this.getFinalMergedApiId(key);
        if(finalApiId == null){
          return;
        }
        updateSuccessNum = this.apiTypeMarkRuleMapper.clearHistoryApiTypeMark(finalApiId,value);
        if(updateSuccessNum == 0){
          log.warn("API类型打标清除历史数据处理-api({})最终合并到api({})中，但数据库中不存在该条api，忽略当前API类型 {} 的清除操作",
              key,finalApiId,CollectionUtil.join(value,"、"));
        }else {
          log.info("API类型打标清除历史数据处理-api({})最终合并到api({})中，成功清除该条api中的API类型 {} 打标历史数据",
              key,finalApiId,CollectionUtil.join(value,"、"));
        }
      }
    }else {
      log.info("API类型打标清除历史数据处理-api({})成功清除该条url中的API类型 {} 打标历史数据",key,CollectionUtil.join(value,"、"));
    }
    log.debug("API类型打标清除历史数据处理-执行处理耗时{}ms",System.currentTimeMillis() -currentTimeMillis);
  }

  /**
   * 清除url中的API类型历史打标记录
   *
   * @param key url主键ID
   * @param value 需要清除的API类型集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/28 15:34
  */
  private void onRemovalUrl(Long key, Set<String> value){
    if(CollectionUtil.isEmpty(value)){
      return;
    }
    long currentTimeMillis = System.currentTimeMillis();
    //直接更新数据库根据返回结果判断是否修改成功
    int updateSuccessNum = this.apiTypeMarkRuleMapper.clearHistoryUrlTypeMark(key,value);
    if(updateSuccessNum == 0){
      //url被转为api，从缓存中查询最终的主键
      Long apiId = this.urlToApiMapping.getIfPresent(key);
      if(apiId != null){
        //当前url被转换为api，继续查找该api是否存在合并
        Long finalApiId = this.getFinalMergedApiId(apiId);
        if(finalApiId == null){
          return;
        }
        updateSuccessNum = this.apiTypeMarkRuleMapper.clearHistoryApiTypeMark(finalApiId,value);
        if(updateSuccessNum == 0){
          log.warn("API类型打标清除历史数据处理-url({})转换为api({})最终合并到api({})中，但数据库中不存在该条api，忽略当前API类型 {} 的清除操作",
              key,apiId,finalApiId,CollectionUtil.join(value,"、"));
        }else {
          log.info("API类型打标清除历史数据处理-url({})转换为api({})最终合并到api({})中，成功清除该条api中的API类型 {} 打标历史数据",
              key,apiId,finalApiId,CollectionUtil.join(value,"、"));
        }
      }else {
        //url和api中都不存在该主键的信息，直接忽略当前数据
        log.warn("API类型打标清除历史数据处理-url({})不存在在数据库中并且也没有转换为api的缓存记录，忽略当前API类型 {} 的清除操作",
            key,CollectionUtil.join(value,"、"));
      }
    }else {
      log.info("API类型打标清除历史数据处理-url({})成功清除该条url中的API类型 {} 打标历史数据",key,CollectionUtil.join(value,"、"));
    }
    log.debug("API类型打标清除历史数据处理-执行处理耗时{}ms",System.currentTimeMillis() -currentTimeMillis);

  }

  private Long getFinalMergedApiId(Long apiId){
    try {
      CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
        Long keyApiId;
        Long valueApiId = apiId;
        do{
          keyApiId = valueApiId;
          valueApiId = this.apiIdMergeMapping.getIfPresent(keyApiId);
        }while (valueApiId != null);
        return keyApiId;
      });
      return future.get(30, TimeUnit.SECONDS);
    }catch (Exception e){
      log.error("API类型打标清除历史数据处理-循环获取合并后的apiId异常，默认返回null",e);
      return null;
    }
  }

  private void recordClearQueue(Set<String> incrementAllApiTypeIdSet,Long id,DelayQueue<ApiTypeMarkClearDelayTask> taskQueue){
    try {
      long currentTimeMillis =  System.currentTimeMillis();
      this.acquireReadLock();
      if (MapUtil.isEmpty(this.apiTypeMarkClearedBOMap)) {
        //不存在需要清除的API类型历史打标数据，立即退出
        return;
      }
      Set<String> existsNeedClearApiTypeIdSet = this.apiTypeMarkClearedBOMap.keySet();
      Set<String> intersectionApiTypeIdSet = CollectionUtil.intersectionDistinct(incrementAllApiTypeIdSet,
          existsNeedClearApiTypeIdSet);
      if (CollectionUtil.isEmpty(intersectionApiTypeIdSet)) {
        //同需要清除的API类型打标数据不存在交集，立即退出
        return;
      }
      //判断新入库的增量apiIdSet中是否同需要清除的API类型打标数据存在重名，如果存在重名则不需要清除
      //获取需要清除的历史API打标名称
      Set<String> clearedApiTypeSet = this.getClearedApiType(incrementAllApiTypeIdSet);
      //除去需要清除的API打标数据后新增的API打标名称
      incrementAllApiTypeIdSet.removeAll(intersectionApiTypeIdSet);
      Set<String> incrementAndExcludeClearApiType = this.getIncrementAndExcludeClearApiType(incrementAllApiTypeIdSet);
      //获取不应该清除历史打标数据的API类型名称，防止删除再创建同名API类型策略导致误删新策略生成的打标数据
      Set<String> intersectionApiTypeSet = CollectionUtil.intersectionDistinct(clearedApiTypeSet,
          incrementAndExcludeClearApiType);
      //添加延迟过期缓存记录
      clearedApiTypeSet.removeAll(intersectionApiTypeSet);
      taskQueue.offer(new ApiTypeMarkClearDelayTask(this.apiTypeClearDelayTaskDuration,id,clearedApiTypeSet));
      log.debug("API类型打标清除历史数据处理-新增一条历史数据清除任务到延迟队列，id-{} typeSet-{}，处理耗时{}ms"
          ,id,CollectionUtil.join(clearedApiTypeSet,"、")
          ,System.currentTimeMillis() -currentTimeMillis);
    } catch (Exception e) {
      log.error("API类型打标清除历史数据处理-API缓存入库校验新增历史打标数据清除缓存异常", e);
    } finally {
      this.releaseReadLock();
    }
  }

  private Set<String> getClearedApiType(Set<String> apiTypeIds) {
    Set<String> apiTypeSet = new HashSet<>();
    for (String apiTypeId : apiTypeIds) {
      ApiTypeMarkClearBO clearBO = this.apiTypeMarkClearedBOMap.get(apiTypeId);
      if(clearBO!= null && CharSequenceUtil.isNotBlank(clearBO.getApiTypeMarkRuleName())){
        apiTypeSet.add(clearBO.getApiTypeMarkRuleName());
      }
    }
    return apiTypeSet;
  }

  private Set<String>  getIncrementAndExcludeClearApiType(Set<String> apiTypeIds) {
    return CollectionUtil.newHashSet(this.apiTypeMarkGraphHandler.getApiTypeMarkRuleNames(apiTypeIds));
  }

  /**
   * 项目正常停止序列化{@link ApiTypeMarkClearHandler#apiTypeMarkClearedBOMap}以等待项目下次启动时加载
   *
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/24 15:38
   */
  private void serializeClearedMap() {
    try {
      FileUtil.writeUtf8String(JSON.toJSONString(this.apiTypeMarkClearedBOMap, true)
          , new File(this.clearMapSavePath));
    } catch (Exception e) {
      log.error("API类型打标清除历史数据处理-序列化apiTypeMarkClearedBOMap对象到文件{}异常", this.clearMapSavePath, e);
    }
  }

  /**
   * 删除API类型策略
   *
   * <br>
   * <ul>
   *   <li>1.更新API类型到{@link ApiTypeMarkClearHandler#apiTypeMarkClearedBOMap}</li>
   *   <li>2.清除现有数据库中的历史API类型打标数据，kafka为消费数据、api缓存未入库数据等都会导致历史API类型数据残留，这些数据通过延时清理进行处理。</li>
   * </ul>
   *
   * @param isClearHistoryApiTypeMark	是否清除历史API累心打标数据
   * @param apiTypeMarkRuleList	需要清除的API类型集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/3/27 15:45
  */
  @Async
  @Transactional(rollbackFor = Exception.class)
  public void delete(YesNoEnum isClearHistoryApiTypeMark, List<ApiTypeMarkRule> apiTypeMarkRuleList) {
    if (YesNoEnum.NO.equals(isClearHistoryApiTypeMark)) {
      return;
    }
    if (CollectionUtil.isEmpty(apiTypeMarkRuleList) || ObjectUtil.isNull(isClearHistoryApiTypeMark)) {
      return;
    }
    try {
      this.acquireWriteLock();
      //添加 需要清除历史数据的API类型打标数据缓存
      for (ApiTypeMarkRule rule : apiTypeMarkRuleList) {
        this.apiTypeMarkClearedBOMap.compute(rule.getApiTypeMarkRuleId(), (s, apiTypeMarkClearBO) -> {
          if (apiTypeMarkClearBO == null) {
            ApiTypeMarkClearBO bo = new ApiTypeMarkClearBO();
            bo.setApiTypeMarkRuleId(rule.getApiTypeMarkRuleId());
            bo.setApiTypeMarkRuleName(rule.getApiTypeMarkRuleName());
            bo.setClearTimestamp(System.currentTimeMillis())
                .setLastActiveTimestamp(null);
            return bo;
          } else {
            apiTypeMarkClearBO.setClearTimestamp(System.currentTimeMillis());
          }
          return apiTypeMarkClearBO;
        });
      }
      //清理数据库中历史API类型打标数据
      Set<String> apiTypeMarkNameStrs = apiTypeMarkRuleList.stream().map(ApiTypeMarkRule::getApiTypeMarkRuleName)
          .filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());
      this.apiTypeMarkRuleMapper.clearHistoryApiTypeMark(null, apiTypeMarkNameStrs);
      this.apiTypeMarkRuleMapper.clearHistoryUrlTypeMark(null,apiTypeMarkNameStrs);
      //序列化对象到文件
      this.serializeClearedMap();
    } finally {
      this.releaseWriteLock();
    }
  }

  private void acquireReadLock() {
    this.readLock.lock();
  }

  private void releaseReadLock() {
    this.readLock.unlock();
  }

  private void acquireWriteLock() {
    this.writeLock.lock();
  }

  private void releaseWriteLock() {
    this.writeLock.unlock();
  }

  /**
   * API类型打标清除历史标记类
   *
   * @author stream.shen
   * @ClassName ApiTypeMarkClearedBO.java
   * @createTime 2024/1/24 14:18:00
   */
  @Data
  @Accessors(chain = true)
  @EqualsAndHashCode(callSuper = true)
  @ToString(callSuper = true)
  public static class ApiTypeMarkClearBO extends ApiTypeMarkRule {
    /**
     * API类型打标规则清除时间戳
     */
    private Long clearTimestamp;

    /**
     * 最近活跃时间
     */
    private Long lastActiveTimestamp;
  }

  /**
   * API类型打标清除历史数据延迟任务类
   *
   * @author stream.shen
   * @date 2024/3/29 3:03
  */
  public static class ApiTypeMarkClearDelayTask implements Delayed{
    /**
     * 延迟过期时间
     */
    private final long endTime;
    /**
     * api或url主键ID
     */
    @Getter
    private final Long id;
    /**
     * 待清除的历史API类型集合
     */
    @Getter
    private final Set<String> typeSet;

    public ApiTypeMarkClearDelayTask(Duration delay,Long id,Set<String> typeSet) {
      this.endTime = System.currentTimeMillis() + delay.toMillis();
      this.id = id;
      this.typeSet = typeSet;
    }

    @Override
    public long getDelay(TimeUnit unit) {
      return unit.convert(endTime - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
    }
    @Override
    public int compareTo(Delayed o) {
      return Long.compare(this.getDelay(TimeUnit.MILLISECONDS), o.getDelay(TimeUnit.MILLISECONDS));
    }
  }

}
