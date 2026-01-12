package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.thread.ThreadUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.RiskFragilityCollectingConfig;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.resources.entity.ResStatisticsAggDesc;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityDeleteEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLog;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.google.common.collect.Queues;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 脆弱性风险数据统计处理器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorStatisticsHandler.java
 * @createTime 2025/11/4 13:21:00
 */
@Slf4j
@Component
public class RiskFragilityStatisticsHandler {

  private final RiskFragilityService riskFragilityService;

  private final RiskFragilityHandleLogService riskFragilityHandleLogService;

  private final RiskFragilityCollectingConfig riskFragilityCollectingConfig;

  private final LinkedBlockingQueue<RiskFragility> toBeUpdateLinkedBlockingQueue;

  private final LoadingCache<Long,YesNoEnum> deletedRiskFragilityIdLoadingCache;

  public RiskFragilityStatisticsHandler(RiskFragilityService riskFragilityService,
      RiskFragilityHandleLogService riskFragilityHandleLogService, AppConfig appConfig) {
    this.riskFragilityService = riskFragilityService;
    this.riskFragilityHandleLogService = riskFragilityHandleLogService;
    this.riskFragilityCollectingConfig = appConfig.getRiskFragilityCollecting();
    this.deletedRiskFragilityIdLoadingCache = Caffeine.newBuilder()
        .expireAfterAccess(4L, TimeUnit.HOURS)
        .maximumSize(100_000L)
        .build(key -> YesNoEnum.NO);
    this.toBeUpdateLinkedBlockingQueue = new LinkedBlockingQueue<>(this.riskFragilityCollectingConfig.getStatisticsBoundedBlockingQueueCapacity());
  }

  public void getStatisticsAggResultsStreamingByHour(Consumer<RiskFragility> riskFragilityConsumer){
    this.riskFragilityService.getBaseMapper()
        .getRiskFragilityStatisticsAggResultByHourStreaming(resultContext ->
            riskFragilityConsumer.accept(resultContext.getResultObject()));
  }

  public void updateBatchById(List<RiskFragility> riskFragilityList){
    this.riskFragilityService.updateBatchById(riskFragilityList);
  }

  public void saveHandleLog(List<RiskFragilityHandleLog> riskFragilityHandleLogList){
    this.riskFragilityHandleLogService.saveBatch(riskFragilityHandleLogList);
  }

  @Scheduled(cron = "#{@appConfig.getRiskFragilityCollecting().getStatisticsTaskCron()}")
  public void autoStatistics() {
    try {
      log.info("脆弱性风险统计入库二次聚合开始");
      ResStatisticsAggDesc resStatisticsAggDesc = this.doStatistics();
      log.info("脆弱性风险统计入库二次聚合成功聚合数据{}条，失败数据{}条，耗时{}ms",
          resStatisticsAggDesc.getAggSuccessCount(), resStatisticsAggDesc.getAggErrorCount(),
          resStatisticsAggDesc.getAggTime());
    } catch (Exception e) {
      log.warn("脆弱性风险统计入库等待二次聚合线程结束异常", e);
    }
  }

  @EventListener(RiskFragilityDeleteEvent.class)
  public void listenRiskFragilityDeleteEvent(RiskFragilityDeleteEvent riskFragilityDeleteEvent){
    if(CollectionUtil.isNotEmpty(riskFragilityDeleteEvent.getRiskFragilityIdList())){
      for (String l : riskFragilityDeleteEvent.getRiskFragilityIdList()) {
        this.deletedRiskFragilityIdLoadingCache.put(Long.parseLong(l),YesNoEnum.YES);
      }
    }
  }

  private void sink(List<RiskFragility> toBeUdpateList,AtomicInteger aggSuccessCount,AtomicInteger aggErrorCount){
    if(CollectionUtil.isEmpty(toBeUdpateList)){
      return;
    }
    List<List<RiskFragility>> batches = CollectionUtil.split(toBeUdpateList, 1000);
    List<CompletableFuture<ResStatisticsAggDesc>> futures = batches.stream()
        .map(batch -> CompletableFuture.supplyAsync(() -> {
          int successNum = 0;
          int errorNum = 0;
          try {
            this.updateBatchById(batch);
            successNum = batch.size();
            log.debug("批量更新脆弱性风险统计完成，批次大小: {}", batch.size());
          } catch (Exception e) {
            errorNum = batch.size();
            log.error("批量更新脆弱性风险统计异常，批次大小: {}", batch.size(), e);
          }

          List<RiskFragilityHandleLog> riskFragilityHandleLogList = new ArrayList<>();
          try {
            riskFragilityHandleLogList = batch.stream()
                .filter(riskFragility -> YesNoEnum.YES.equals(riskFragility.getRiskFragilityCurrHandleIsRepaired())
                    && YesNoEnum.NO.equals(this.deletedRiskFragilityIdLoadingCache.get(Long.parseLong(riskFragility.getRiskFragilityId()))))
                .map(riskFragility -> new RiskFragilityHandleLog()
                    .setRiskFragilityId(Long.parseLong(riskFragility.getRiskFragilityId()))
                    .setPolicyFragilityId(riskFragility.getPolicyFragilityId())
                    .setRiskFragilityHandleTime(riskFragility.getRiskFragilityCurrHandleTime())
                    .setRiskFragilityHandleStatus(riskFragility.getRiskFragilityCurrHandleStatus().getValue())
                    .setRiskFragilityHandleComment(riskFragility.getRiskFragilityCurrHandleComment())).toList();
            this.saveHandleLog(riskFragilityHandleLogList);
          }catch (Exception e){
            log.error("批量新增脆弱性风险处理记录异常，批次大小：{}",riskFragilityHandleLogList.size());
          }

          return new ResStatisticsAggDesc(successNum,errorNum,0L);
        }, Executors.newVirtualThreadPerTaskExecutor())).toList();

    // 等待所有批次完成并统计结果
    for (CompletableFuture<ResStatisticsAggDesc> future : futures) {
      try {
        ResStatisticsAggDesc aggDesc = future.get();
        aggSuccessCount.addAndGet(aggDesc.getAggSuccessCount());
        aggErrorCount.addAndGet(aggDesc.getAggErrorCount());
      } catch (Exception e) {
        log.error("获取批量更新结果异常", e);
      }
    }
  }

  private ResStatisticsAggDesc doStatistics(){
    long startTime = System.currentTimeMillis();
    AtomicInteger aggSuccessCount = new AtomicInteger(0);
    AtomicInteger aggErrorCount = new AtomicInteger(0);

    //异步流式查询推送到缓存有界队列
    AtomicBoolean isStreamingEnd = new AtomicBoolean(false);
    ThreadUtil.execAsync(() -> {
      this.getStatisticsAggResultsStreamingByHour(riskFragility -> {
        try {
          this.toBeUpdateLinkedBlockingQueue.put(riskFragility);
        }catch (Exception e){
          log.warn("脆弱性风险统计入库-等待推送到带更新缓存队列异常，丢弃脆弱性风险数据：{}", JSONObject.toJSONString(riskFragility),e);
        }
      });
      //使能流式查询结束标识
      isStreamingEnd.set(true);
    });

    //异步虚拟线程拉取队列数据批量更新到数据库
    Future<?> update2DbFuture = ThreadUtil.execAsync(() -> {
      List<RiskFragility> toBeUdpateList = new ArrayList<>();
      while (!isStreamingEnd.get()){
        try {
          Queues.drain(this.toBeUpdateLinkedBlockingQueue, toBeUdpateList,
              this.riskFragilityCollectingConfig.getStatisticsBoundedBlockingQueueCapacity(), 10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
          log.warn("行为风险统计入库-从缓存队列中获取待更新行为风险数据被中断");
          Thread.currentThread().interrupt();
        }
        this.sink(toBeUdpateList,aggSuccessCount,aggErrorCount);
      }
      toBeUdpateList.clear();
      this.toBeUpdateLinkedBlockingQueue.drainTo(toBeUdpateList);
      this.sink(toBeUdpateList,aggSuccessCount,aggErrorCount);
    });

    try {
     update2DbFuture.get();
    }catch (Exception e){
      log.warn("行为风险统计入库-等待批量更新到数据库异常",e);
    }

    return new ResStatisticsAggDesc(aggSuccessCount.get(),aggErrorCount.get(),System.currentTimeMillis() - startTime);
  }

}
