package com.dbappsecurity.aas.module.audit.log.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.audit.log.entity.AuditAggLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditAggConfig;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditAggMapper;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;

/**
 * 审计日志数据聚合服务类
 *
 * @author zhen.li
 * @ClassName LogAuditAggService.java
 * @createTime 2023/10/10 11:33:00
 */
@Slf4j
@Service
public class LogAuditAggService extends ServiceImpl<LogAuditAggMapper, AuditAggLog> {

  private static final Integer SINGLE_HANDLE_SIZE = 2000;

  private final ResApiMapper resApiMapper;
  private final SystemConfigService systemConfigService;
  private final LogAuditAggConfig logAuditAggConfig;
  private final JdbcTemplate clickhouseJdbcTemplate;

  public LogAuditAggService(ResApiMapper resApiMapper, SystemConfigService systemConfigService,
      JdbcTemplate clickhouseJdbcTemplate) {
    this.resApiMapper = resApiMapper;
    this.systemConfigService = systemConfigService;
    this.logAuditAggConfig = systemConfigService.getConfigBean(LogAuditAggConfig.class);
    this.clickhouseJdbcTemplate = clickhouseJdbcTemplate;
  }

  public LogAuditAggConfig getLogAuditAggConfig() {
    return systemConfigService.getConfigBean(LogAuditAggConfig.class);
  }

  private boolean checkLogAuditAggEnabled() {
    return YesNoEnum.YES.getValue().equals(Integer.valueOf(logAuditAggConfig.getLogAuditAggEnable()));
  }

  private void splitBatchIdList(List<String> idList, Function<List<String>, Integer> function) {
    if (idList.size() > SINGLE_HANDLE_SIZE) {
      List<List<String>> splitIdList = CollUtil.split(idList, SINGLE_HANDLE_SIZE);
      splitIdList.forEach(function::apply);
    } else {
      function.apply(idList);
    }
  }

  @Deprecated
  public void saveAuditAggLogs(AuditLogEvent auditLogEvent, ResApiIncrement resApiIncrement, String appId) {
    // 判断是否开启审计日志数据聚合功能
    if (checkLogAuditAggEnabled()) {
      AuditAggLog auditAggLog = AuditAggLog.convert(auditLogEvent, resApiIncrement, appId);
      this.baseMapper.saveAuditAggLogs(auditAggLog);
    }
  }

  public void saveAuditAggLogs(AuditLogEvent auditLogEvent,Long apiId, String appId) {
    // 判断是否开启审计日志数据聚合功能
    if (checkLogAuditAggEnabled()) {
      AuditAggLog auditAggLog = AuditAggLog.convert(auditLogEvent, apiId, appId);
      this.baseMapper.saveAuditAggLogs(auditAggLog);
    }
  }

  public void updateBatchAuditAggLogsByApi(ResApi resApi, List<String> apiIdList) {
    apiIdList.add(resApi.getApiId());
    // 判断是否开启审计日志数据聚合功能
    if (CollUtil.isNotEmpty(apiIdList) && checkLogAuditAggEnabled()) {

      try {
        Function<List<String>, Integer> function = idList -> {
          String updateSql = "alter table log_audit_agg update api_id = ?, api_path = ? where api_id = ?";
          clickhouseJdbcTemplate.batchUpdate(updateSql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
              ps.setLong(1, Long.parseLong(resApi.getApiId()));
              ps.setString(2, resApi.getApiPath());
              ps.setLong(3, Long.parseLong(idList.get(i)));
            }

            @Override
            public int getBatchSize() {
              return idList.size();
            }
          });
          return 1;
        };
        this.splitBatchIdList(apiIdList, function);
      } catch (Exception e) {
        log.error("根据API资源ID，批量更新审计日志聚合数据异常", e);
      }
    }
  }

  public void updateBatchAuditAggLogsByApp(String targetAppId, List<String> appIdList) {
    // 判断是否开启审计日志数据聚合功能
    if (CollUtil.isNotEmpty(appIdList) && checkLogAuditAggEnabled()) {
      try {
        Function<List<String>, Integer> function = idList -> {
          String updateSql = "alter table log_audit_agg update app_id = ? where app_id = ?";
          clickhouseJdbcTemplate.batchUpdate(updateSql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
              ps.setLong(1, Long.parseLong(targetAppId));
              ps.setLong(2, Long.parseLong(appIdList.get(i)));
            }

            @Override
            public int getBatchSize() {
              return appIdList.size();
            }
          });
          return 1;
        };
        this.splitBatchIdList(appIdList, function);
      } catch (Exception e) {
        log.error("根据应用资源ID，批量更新审计日志聚合数据异常", e);
      }
    }
  }

  public void deleteBatchAuditAggLogs(List<String> apiIdList) {
    // 判断是否开启审计日志数据聚合功能
    if (checkLogAuditAggEnabled()) {
      try {
        Function<List<String>, Integer> function = idList -> {
          String deleteSql = "alter table log_audit_agg delete where api_id = ?";
          clickhouseJdbcTemplate.batchUpdate(deleteSql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
              ps.setLong(1, Long.parseLong(apiIdList.get(i)));
            }

            @Override
            public int getBatchSize() {
              return apiIdList.size();
            }
          });
          return 1;
        };
        this.splitBatchIdList(apiIdList, function);
      } catch (Exception e) {
        log.error("根据API资源ID，批量删除审计日志聚合数据异常", e);
      }
    }
  }

  public void initAuditAggLog() {
    List<ResApi> resApiList = new LambdaQueryChainWrapper<>(this.resApiMapper)
        .eq(ResApi::getApiClass, ApiClassEnum.API)
        .list();
    ThreadPoolExecutor executor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new CustomizableThreadFactory("auditAggLog-init-thread-pool-"));
    CountDownLatch countDownLatch = new CountDownLatch(resApiList.size());
    try {
      LogAuditQuery commonQuery = new LogAuditQuery();
      DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
      if (StrUtil.isNotBlank(logAuditAggConfig.getLogAuditAggInitStartTime())) {
        try {
          LocalDateTime startDateTime = LocalDateTimeUtil.parse(logAuditAggConfig.getLogAuditAggInitStartTime(), dtf);
          commonQuery.setStartTime(String.valueOf(LocalDateTimeUtil.toEpochMilli(startDateTime)));
        } catch (Exception e) {
          log.error("审计日志聚合数据初始化开始时间解析失败", e);
        }
      }
      if (StrUtil.isNotBlank(logAuditAggConfig.getLogAuditAggInitEndTime())) {
        try {
          LocalDateTime startDateTime = LocalDateTimeUtil.parse(logAuditAggConfig.getLogAuditAggInitEndTime(), dtf);
          commonQuery.setEndTime(String.valueOf(LocalDateTimeUtil.toEpochMilli(startDateTime)));
        } catch (Exception e) {
          log.error("审计日志聚合数据初始化结束时间解析失败", e);
        }
      }
      resApiList.forEach(resApi -> executor.submit(() -> {
        long startMills = System.currentTimeMillis();
        log.info("当前API资源ID为：{} 将该API相关的历史审计日志数据入库开始", resApi.getApiId());
        commonQuery.setApiPathQueryConditionList(ApiIds2PathSegmentsConverter.getInstance().convert(resApi.getApiId()));
        if (CollUtil.isNotEmpty(commonQuery.getApiPathQueryConditionList())) {
          this.baseMapper.saveAuditAggLogByConditions(commonQuery, resApi.getApiId(), resApi.getAppId(), resApi.getApiPath());
        }
        countDownLatch.countDown();
        log.info("当前API资源ID为：{} 将该API相关的历史审计日志数据入库结束，耗时：{} ms", resApi.getApiId(), System.currentTimeMillis() - startMills);
      }));

      countDownLatch.await();
    } catch (Exception e) {
      log.error("初始化API审计日志聚合数据异常", e);
    } finally {
      executor.shutdown();
    }
  }

}
