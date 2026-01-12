package com.dbappsecurity.aas.module.pcap.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.pcap.config.PcapConfig;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysis;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisCommandConfig;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisDeletedEvent;
import com.dbappsecurity.aas.module.pcap.entity.enums.PcapAnalysisStatusEnum;
import com.dbappsecurity.aas.module.pcap.mapper.PcapAnalysisMapper;
import com.dbappsecurity.aas.utils.FutureUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * PCAP包重放执行器
 *
 * @author stream.shen
 * @ClassName PcapAnalysisTaskHandler.java
 * @createTime 2025/9/17 11:05:00
 */
@Slf4j
@Component
public class PcapAnalysisTaskHandler {

  private final ThreadPoolExecutor pcapAnalysisTaskExecutor;

  /**
   * 重放任务当前运行标识
   */
  private final AtomicBoolean pcapAnalysisRunning;

  private final Cache<Long, PcapAnalysis> deletedPcapAnalysisCache;

  private final PcapAnalysisMapper pcapAnalysisMapper;

  private final PcapConfig pcapConfig;

  public PcapAnalysisTaskHandler(PcapAnalysisMapper pcapAnalysisMapper, AppConfig appConfig) {
    this.pcapConfig = appConfig.getPcapManage();
    this.pcapAnalysisMapper = pcapAnalysisMapper;
    this.pcapAnalysisTaskExecutor = this.buildPcapAnalysisTaskExecutor(this.pcapConfig.getMultipleThreadSize());
    this.pcapAnalysisRunning = new AtomicBoolean(false);
    this.deletedPcapAnalysisCache = this.buildDeletedPcapAnalysisCache();
  }

  private Cache<Long, PcapAnalysis> buildDeletedPcapAnalysisCache() {
    return Caffeine.newBuilder()
            .initialCapacity(100)
            .maximumSize(3000L)
            .expireAfterAccess(Duration.ofHours(3))
            .build();
  }

  private ThreadPoolExecutor buildPcapAnalysisTaskExecutor(int multipleThreadSize) {
    return new ThreadPoolExecutor(multipleThreadSize,
            multipleThreadSize,
            60,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1000),
            new ThreadFactoryBuilder().setNameFormat("pcap-analysis-").build());
  }

  /**
   * 启动PCAP重放执行，采用定时和主动两种触发机制
   *
   * @return void
   * @author stream.shen
   * @date 2025/9/17 11:28
   */
  @Scheduled(fixedDelay = 30L, initialDelay = 10L, timeUnit = TimeUnit.SECONDS)
  @Async
  @EventListener(PcapAnalysis.class)
  public void ensurePcapAnalysisTask() {
    if (this.pcapAnalysisRunning.get()) {
      log.info("PACA重放-重放任务已经在执行中");
      return;
    }
    if (!this.pcapAnalysisRunning.compareAndSet(false, true)) {
      log.info("PACA重放-重放任务已被其他线程开启");
      return;
    }
    log.info("PCAP重放-重放任务准备开启");
    startMultiplePcapAnalysisTask();
    log.info("PACA重放-重放任务开启成功");
  }

  public void startMultiplePcapAnalysisTask() {
    while (this.pcapAnalysisRunning.get()) {
      List<PcapAnalysis> queuingPcapAnalysisTasks;
      try {
        queuingPcapAnalysisTasks = this.getQueuingPcapAnalysisTasks(this.pcapConfig.getMultipleThreadSize());
      } catch (Exception e) {
        log.error("PCAP重放-获取待重放任务异常", e);
        queuingPcapAnalysisTasks = CollectionUtil.newArrayList();
      }

      if (CollectionUtil.isEmpty(queuingPcapAnalysisTasks)) {
        this.pcapAnalysisRunning.set(false);
        continue;
      }

      List<Future<?>> futureList = queuingPcapAnalysisTasks.stream()
              .filter(this::lockPcapAnalysis)
              .map(this::dispatchPcapAnalysisAsync)
              .collect(Collectors.toList());

      FutureUtil.waitQuietly(futureList);
    }
  }

  /**
   * 执行PCAP包重放
   *
   * @param pcapAnalysis
   * @return java.util.concurrent.Future<?>
   * @throws
   * @author stream.shen
   * @date 2025/9/17 13:52
   */
  private Future<?> dispatchPcapAnalysisAsync(PcapAnalysis pcapAnalysis) {
    return this.pcapAnalysisTaskExecutor.submit(() -> {
      try {
        long starTime = System.currentTimeMillis();
        this.replayPcap(pcapAnalysis);
        long durationTimes = System.currentTimeMillis() - starTime;
        this.markPcapAnalysisReplaySuccess(pcapAnalysis, "重放成功，耗时" + durationTimes + "ms");
      } catch (Exception e) {
        log.error("PCAP重放-重放pcap({})异常", JSONObject.toJSONString(pcapAnalysis), e);
        this.markPcapAnalysisReplayFailed(pcapAnalysis, e.getMessage());
      }
    });
  }

  private void markPcapAnalysisReplayFailed(PcapAnalysis pcapAnalysis, String reason) {
    pcapAnalysis.setPcapAnalysisStatus(PcapAnalysisStatusEnum.ANALYSIS_FAILED)
            .setPcapAnalysisExecDetail(reason);
    try {
      this.pcapAnalysisMapper.updateById(pcapAnalysis);
    } catch (Exception e) {
      log.error("PCAP重放-无法将PCAP任务({})状态标记为成功，忽略该任务", pcapAnalysis.getPcapAnalysisId(), e);
    }
  }

  private void markPcapAnalysisReplaySuccess(PcapAnalysis pcapAnalysis, String execDetail) {
    pcapAnalysis.setPcapAnalysisStatus(PcapAnalysisStatusEnum.ANALYSIS_COMPLETED)
            .setPcapAnalysisExecDetail(execDetail);
    try {
      this.pcapAnalysisMapper.updateById(pcapAnalysis);
    } catch (Exception e) {
      log.error("PCAP重放-无法将PCAP任务({})状态标记为失败，忽略该任务", pcapAnalysis.getPcapAnalysisId(), e);
    }
  }

  private void replayPcap(PcapAnalysis pcapAnalysis) {
    PcapAnalysisCommandConfig pcapAnalysisCommandConfig;
    String pcapAnalysisCommandConfigStr = pcapAnalysis.getPcapAnalysisCommandConfig();
    try {
      pcapAnalysisCommandConfig = JSONObject.parseObject(pcapAnalysisCommandConfigStr, PcapAnalysisCommandConfig.class);
    } catch (Exception e) {
      log.error("PCAP重放-反序列化{}为PCAP重放指令参数配置类异常，忽略该数据", pcapAnalysisCommandConfigStr);
      throw e;
    }
    List<String> commands = new ArrayList<>();
    commands.add("tcpreplay");
    commands.add("-q");
    commands.add("-i");
    commands.add(pcapAnalysis.getPcapAnalysisPlaybackNetworkPort());
    Double multiplier = pcapAnalysisCommandConfig.getMultiplier();
    Double mbps = pcapAnalysisCommandConfig.getMbps();
    if (multiplier != 0) {
      commands.add("-x");
      commands.add(multiplier.toString());
    } else if (mbps != 0) {
      commands.add("-M");
      commands.add(mbps.toString());
    } else {
      commands.add("-x");
      commands.add("1");
    }
    commands.add(pcapAnalysis.getPcapAnalysisFilePath());
    Process process = RuntimeUtil.exec(commands.toArray(new String[0]));
    String result = RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
    try {
      int exitCode = process.waitFor();
      if (exitCode != 0) {
        throw new RuntimeException(result);
      }
    } catch (InterruptedException e) {
      throw new RuntimeException(result);
    } finally {
      RuntimeUtil.destroy(process);
    }
  }


  /**
   * 锁定当前正在放包的pcap重放任务
   *
   * @param pcapAnalysis pcap重放任务
   * @return boolean
   * @throws
   * @author stream.shen
   * @date 2025/9/17 13:43
   */
  private boolean lockPcapAnalysis(PcapAnalysis pcapAnalysis) {
    boolean lockSuccess;
    try {
      //判断当前包是否已经被删除
      if (this.deletedPcapAnalysisCache.getIfPresent(pcapAnalysis.getPcapAnalysisId()) != null) {
        log.info("PCAP重放-锁定PCAP重放任务({})失败，该任务已经被删除", JSONObject.toJSONString(pcapAnalysis));
        return false;
      }

      lockSuccess = new LambdaUpdateChainWrapper<>(this.pcapAnalysisMapper)
              .set(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.ANALYZING)
              .set(PcapAnalysis::getUpdateTime, LocalDateTime.now())
              .eq(PcapAnalysis::getPcapAnalysisId, pcapAnalysis.getPcapAnalysisId())
              .eq(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.TO_BE_ANALYZED)
              .update();
    } catch (Exception e) {
      log.error("PCAP重放-锁定PCAP重放任务({})状态为分析中异常", JSONObject.toJSONString(pcapAnalysis), e);
      lockSuccess = false;
    }
    log.debug("PCAP重放-已完成PCAP重放任务{}的锁定，结果{}", pcapAnalysis.getPcapAnalysisId(), lockSuccess);

    if (lockSuccess) {
      pcapAnalysis.setPcapAnalysisStatus(PcapAnalysisStatusEnum.ANALYZING);
    }
    return lockSuccess;
  }

  /**
   * 按照特定排序返回指定数量的pcap外送任务集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.pcap.entity.PcapAnalysis>
   * @author stream.shen
   * @date 2025/9/17 13:22
   */
  private List<PcapAnalysis> getQueuingPcapAnalysisTasks(int size) {
    return new LambdaQueryChainWrapper<>(this.pcapAnalysisMapper)
            .eq(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.TO_BE_ANALYZED)
            .last(" LIMIT " + size)
            .orderBy(true, true, PcapAnalysis::getPcapAnalysisLastAnalysisTime)
            .list();
  }

  @EventListener(PcapAnalysisDeletedEvent.class)
  public void deletedPcapAnalysisListener(PcapAnalysisDeletedEvent deletedEvent) {
    if (deletedEvent == null) {
      return;
    }

    if (CollectionUtil.isEmpty(deletedEvent.getPcapAnalyses())) {
      return;
    }

    for (PcapAnalysis pcapAnalysis : deletedEvent.getPcapAnalyses()) {
      try {
        this.deletedPcapAnalysisCache.put(pcapAnalysis.getPcapAnalysisId(), pcapAnalysis);
        FileUtil.del(pcapAnalysis.getPcapAnalysisFilePath());
      } catch (Exception e) {
        log.error("PCAP重放-pcap任务({})删除对应包文件异常，忽略该数据", JSONObject.toJSONString(pcapAnalysis), e);
      }
    }
  }

}
