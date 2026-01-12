package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter.Feature;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.resources.ResApiRiskFragilityCountRefreshEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLogStatisticsBO;
import com.dbappsecurity.aas.module.resources.entity.ResApiUpdateData;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeLogMapper;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiUpdateDataService;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import lombok.extern.slf4j.Slf4j;
import net.agkn.hll.HLL;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * API资源数据统计处理器
 *
 * @author stream.shen
 * @ClassName ResApiStatisticsHandler.java
 * @createTime 2024/11/6 16:07:00
 */
@Slf4j
@Component
public class ResApiStatisticsHandler {

  private final LogAuditService logAuditService;

  private final ResApiMergeLogMapper resApiMergeLogMapper;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final ResApiUpdateDataService resApiUpdateDataService;

  private final Snowflake snowflake;

  // 默认生成5个许可，由于虚拟线程创建的数量无限制，避免过多虚拟线程占用太多数据库连接
  private final Semaphore semaphore = new Semaphore(5);

  public ResApiStatisticsHandler(LogAuditService logAuditService, ResApiMergeLogMapper resApiMergeLogMapper,
      ResApiDataTagHitLogService resApiDataTagHitLogService,
      ResApiUpdateDataService resApiUpdateDataService, Snowflake snowflake) {
    this.logAuditService = logAuditService;
    this.resApiMergeLogMapper = resApiMergeLogMapper;
    this.resApiDataTagHitLogService = resApiDataTagHitLogService;
    this.resApiUpdateDataService = resApiUpdateDataService;
    this.snowflake = snowflake;
  }

  @Scheduled(cron = "#{@appConfig.getApiCollecting().getStatisticsTaskCron()}")
  public void autoStatistics() {
    try {
      // 此处依然使用虚拟线程池，使用Semaphore限制同时访问数据库的虚拟线程数量，避免数据库连接过多
      // 拿不到访问许可的线程则挂起，虚拟线程挂起的开销很低，比传统线程池的阻塞要高效很多
      try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
        long millis = System.currentTimeMillis();
        log.info("API资源统计入库二次聚合开始");
        this.doResApiStatistics(executor);

        // 二次聚合API资源的数据标签命中详情数据
        log.info("API资源统计入库二次聚合API资源的数据标签命中详情数据开始");
        this.doResApiTagHitDetailStatistics(executor);
        log.info("API资源统计入库二次聚合API资源的数据标签命中详情数据结束");

        log.info("API资源统计入库二次聚合成，耗时{}ms", System.currentTimeMillis() - millis);
      }
    } catch (Exception e) {
      log.warn("API资源统计入库等待二次聚合线程结束异常", e);
    } finally {
      // 下发API脆弱性风险数量刷新事件
      EventPublisher.publishEventAsync(new ResApiRiskFragilityCountRefreshEvent());
    }
  }

  public List<ResApi> getResApiStatisticsAggByHour() {
    return this.logAuditService.getBaseMapper().getResApiStatisticsAggByHour();
  }

  public List<ResApiDataTagHitLogStatisticsBO> getResApiTagHitDetailStatisticsAggByHour() {
    return this.logAuditService.getBaseMapper().getResApiDataTagHitDetailStatisticsAggByHour();
  }

  private void doResApiStatistics(ExecutorService executor) {
    long startTime = System.currentTimeMillis();

    //查询t_res_api_merge_record_log表查询过去两小时内的所有应用合并记录
    List<ResApiMergeEvent> resApiMergeEventList = this.resApiMergeLogMapper.findMergeEventList(2);
    if(CollectionUtil.isNotEmpty(resApiMergeEventList)){
      for (ResApiMergeEvent mergeEvent : resApiMergeEventList) {
        String toApiId = mergeEvent.getMergeToApiId();
        List<String> fromApiIds = CollectionUtil.newArrayList(mergeEvent.getMergedApiIdList());
        for (List<String> list : CollectionUtil.split(fromApiIds, 2000)) {
          this.logAuditService.getBaseMapper().updateResApiStatisticsHourly(list,toApiId);
        }
      }
      log.info("API资源统计入库聚合前更新合并后API主键ID完成，总计将{}条原始api更新为{}条合并后api，耗时{}ms",resApiMergeEventList.stream().mapToInt(el->CollectionUtil.size(el.getMergedApiIdList())).sum()
          ,CollectionUtil.size(resApiMergeEventList),System.currentTimeMillis() - startTime);
    }

    List<ResApi> resApiStatisticsAgg = this.getResApiStatisticsAggByHour();
    if (CollectionUtil.isNotEmpty(resApiStatisticsAgg)) {
      // 当前任务批次ID（本次任务全程一致）
      String batchId = snowflake.nextIdStr();
      // 为本批次创建分区
      this.resApiUpdateDataService.createBatchPartitionIfNotExists(batchId);

      // 分批处理，每批1000条
      int batchSize = 1000;
      List<List<ResApi>> batches = CollectionUtil.split(resApiStatisticsAgg, batchSize);
      List<CompletableFuture<Void>> futureList = new ArrayList<>();
      for (List<ResApi> batch : batches) {
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
          try {
            // 使用Semaphore限制并发数为5，避免过多占用数据库连接
            semaphore.acquire();

            try {
              // 暂存更新数据：本批次的 staging 记录
              List<ResApiUpdateData> updateStagingRecords = new ArrayList<>();

              // 将统计结果写入 staging 分区表
              batch.forEach(el -> {
                ResApiUpdateData resApiUpdateData = new ResApiUpdateData();
                BeanUtils.copyProperties(el, resApiUpdateData);
                resApiUpdateData.setBatchId(batchId);
                resApiUpdateData.setLastActiveTime(LocalDateTime.now());
                updateStagingRecords.add(resApiUpdateData);
              });

              // 1000条一批，批量插入 staging 表
              if (!updateStagingRecords.isEmpty()) {
                this.resApiUpdateDataService.saveBatch(updateStagingRecords);
              }
            } finally {
              semaphore.release();
            }
          } catch (InterruptedException e) {
            log.error("批量更新API资源的数据统计被中断", e);
            Thread.currentThread().interrupt();
          } catch (Exception e) {
            log.error("批量更新API资源统计异常，批次大小: {}", batch.size(), e);
          }
        }, executor);
        futureList.add(future);
      }

      CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

      // 所有批次插入完成后，统一更新主表，每次更新10w条，避免大事务
      long count = this.resApiUpdateDataService.lambdaQuery().eq(ResApiUpdateData::getBatchId, batchId).count();
      int updateBatchSize = 100000;
      for (int i = 0; i < count; i += updateBatchSize) {
        this.resApiUpdateDataService.batchUpdateResApi(batchId, updateBatchSize, i);
        log.info("API资源统计入库聚合更新进度：{}/{}", Math.min((long) i + updateBatchSize, count), count);
      }
      
      // 更新完成后，删除本批次对应的分区
      this.resApiUpdateDataService.dropBatchPartition(batchId);
    }

    log.info("API资源统计入库聚合完成，耗时{}ms", System.currentTimeMillis() - startTime);
  }

  protected void doResApiTagHitDetailStatistics(ExecutorService executor) {
    long startTime = System.currentTimeMillis();
    List<ResApiDataTagHitLogStatisticsBO> resApiTagHitDetailStatisticsAgg = this.getResApiTagHitDetailStatisticsAggByHour();
    if (CollectionUtil.isNotEmpty(resApiTagHitDetailStatisticsAgg)) {
      // 当前任务批次ID（本次任务全程一致）
      String batchId = snowflake.nextIdStr();
      // 为本批次创建分区
      this.resApiUpdateDataService.createBatchPartitionIfNotExists(batchId);

      // 分批处理，每批1000条
      int batchSize = 1000;
      List<List<ResApiDataTagHitLogStatisticsBO>> batches = CollectionUtil.split(resApiTagHitDetailStatisticsAgg,
          batchSize);
      List<CompletableFuture<Void>> futureList = new ArrayList<>();
      for (List<ResApiDataTagHitLogStatisticsBO> batch : batches) {
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
          try {
            // 使用Semaphore限制并发数为5，避免过多占用数据库连接
            semaphore.acquire();

            try {
              // 收集本批次的新增命中详情记录与需要更新的API
              List<String> apiIdsToRefresh = new ArrayList<>();
              List<ResApiDataTagHitLog> newHitLogs = new ArrayList<>();
              // 暂存更新数据：本批次的 staging 记录
              List<ResApiUpdateData> updateStagingRecords = new ArrayList<>();

              for (ResApiDataTagHitLogStatisticsBO bo : batch) {
                String existedDataTagHitDetail = bo.getExistedDataTagHitDetail();
                Map<String, List<String>> aggDataTagHitDetail = bo.getAggDataTagHitDetails();
                ResApiDataTagHitLog hitLog = this.resApiDataTagHitLogService.getOrBuildByResApiId(
                    String.valueOf(bo.getApiId()));
                hitLog.setResApiDataTagHitDetail(existedDataTagHitDetail);
                Map<String, HLL> aggTagNameHLLMapping = this.generateTagNameHLLMappingForAgg(aggDataTagHitDetail);
                Pair<ResApiDataTagHitLog, Long> hitLogLongPair = this.mergeDataTagHitDetail(hitLog,
                    aggTagNameHLLMapping);
                if (hitLogLongPair != null) {
                  // 1、准备批量插入的新命中详情记录（主键置空以便重新生成）
                  ResApiDataTagHitLog newHitLog = hitLogLongPair.getLeft();
                  newHitLog.setResApiDataTagHitLogId(null);
                  apiIdsToRefresh.add(String.valueOf(bo.getApiId()));
                  newHitLogs.add(newHitLog);

                  // 2、把对 t_res_api 的更新改为写入 staging 分区表
                  ResApiUpdateData staging = new ResApiUpdateData()
                      .setApiId(String.valueOf(bo.getApiId()))
                      .setApiNoRepeatDataVolume(hitLogLongPair.getRight())
                      .setUpdateTime(LocalDateTime.now())
                      .setBatchId(batchId);
                  updateStagingRecords.add(staging);
                }
              }

              // 批量删除旧记录并批量插入新记录（仅处理本批次有变更的API）
              if (!newHitLogs.isEmpty()) {
                this.resApiDataTagHitLogService.removeByResApiList(apiIdsToRefresh);
                this.resApiDataTagHitLogService.saveBatch(newHitLogs);
              }

              // 1000条一批，批量插入 staging 表
              if (!updateStagingRecords.isEmpty()) {
                this.resApiUpdateDataService.saveBatch(updateStagingRecords);
              }

              log.debug("数据标签命中详情处理完成，已写入暂存分区表，批次大小: {}", batch.size());
            } finally {
              semaphore.release();
            }
          } catch (InterruptedException e) {
            log.error("批量更新API资源的数据标签命中详情数据统计被中断", e);
            Thread.currentThread().interrupt();
          } catch (Exception e) {
            log.error("数据标签命中详情处理异常，批次大小: {}", batch.size(), e);
          }
        }, executor);
        futureList.add(future);
      }

      CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        // 所有批次插入完成后，统一更新主表，每次更新10w条，避免大事务
        long count = this.resApiUpdateDataService.lambdaQuery().eq(ResApiUpdateData::getBatchId, batchId).count();
        int updateBatchSize = 100000;
        for (int i = 0; i < count; i += updateBatchSize) {
          this.resApiUpdateDataService.batchUpdateResApiNoRepeatDataVolume(batchId, updateBatchSize, i);
          log.info("API资源数据标签命中详情统计入库聚合更新进度：{}/{}", Math.min((long) i + updateBatchSize, count), count);
        }
        
        // 更新完成后，删除本批次对应的分区
        this.resApiUpdateDataService.dropBatchPartition(batchId);
    }

    log.info("API资源的数据标签命中详情统计入库聚合完成，耗时{}ms", System.currentTimeMillis() - startTime);
  }

  private Map<String, HLL> generateTagNameHLLMappingForAgg(Map<String, List<String>> aggDataTagHitDetail) {
    Map<String, HLL> tagNameHLLMapping = new ConcurrentHashMap<>(0);
    if (CollUtil.isEmpty(aggDataTagHitDetail)) {
      return tagNameHLLMapping;
    }
    for (Entry<String, List<String>> dataTagEntry : aggDataTagHitDetail.entrySet()) {
      String dataTagName = dataTagEntry.getKey();
      List<String> hitValues = dataTagEntry.getValue();
      tagNameHLLMapping.compute(dataTagName, (k, v) -> {
        if (v == null) {
          v = new HLL(16, 5);
        }
        for (String hitValue : hitValues) {
          long hashedValue = Hashing.murmur3_128()
              .hashString(hitValue, StandardCharsets.UTF_8)
              .asLong();
          v.addRaw(hashedValue);
        }

        return v;
      });
    }
    return tagNameHLLMapping;
  }

  private Pair<ResApiDataTagHitLog, Long> mergeDataTagHitDetail(ResApiDataTagHitLog hitLog, Map<String, HLL> aggTagNameHLLMapping) {
    if (aggTagNameHLLMapping.isEmpty()) {
      return null;
    }

    Map<String, HLL> existingHLL = hitLog.generateTagNameHLLMapping();
    Map<String, HLL> allDataDLLMapping = new HashMap<>(existingHLL);

    for (Entry<String, HLL> incrementDataTagEntry : aggTagNameHLLMapping.entrySet()) {
      String dataTagName = incrementDataTagEntry.getKey();
      HLL dataTagDetailDLL = incrementDataTagEntry.getValue();
      allDataDLLMapping.compute(dataTagName, (k, v) -> {
        if (v == null) {
          return dataTagDetailDLL;
        }

        v.union(dataTagDetailDLL);

        return v;
      });
    }

    JSONObject hitLogObj = new JSONObject(allDataDLLMapping.size());
    long apiDistinctDataNum = 0;
    for (Entry<String, HLL> hitLogEntry : allDataDLLMapping.entrySet()) {
      String dataTag = hitLogEntry.getKey();
      HLL hll = hitLogEntry.getValue();
      apiDistinctDataNum += hll.cardinality();

      byte[] hllBytes = hll.toBytes();
      hitLogObj.put(dataTag, hllBytes);
    }

    String hitLogDetail = hitLogObj.toJSONString(Feature.WriteByteArrayAsBase64);
    hitLog.setResApiDataTagHitDetail(hitLogDetail);

    return Pair.of(hitLog, apiDistinctDataNum);
  }
}
