package com.dbappsecurity.aas.module.risk.behavior;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.StrUtil;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.LiteTimeoutBlockingWaitStrategy;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 行为风险关联API资源主逻辑
 *
 * @author zhen.li
 * @ClassName RiskBehaviorRelateResApiMain.java
 * @createTime 2024/10/24 10:58:00
 */
@Slf4j
@Component
public class RiskBehaviorRelateResApiMain {

  /**
   * 往队列中添加数据标识
   */
  private final AtomicBoolean dataProducingFlag;

  private final List<String> singleApiPolicyBehaviorIdList;

  private final RingBuffer<RiskBehaviorRelateResApiEvent> auditIdRingBuffer;

  private final Disruptor<RiskBehaviorRelateResApiEvent> auditIdTaskDisruptor;

  private final Map<String, RiskBehaviorAuditIdCache> riskBehaviorAuditIdCacheMap;

  private final ScheduledExecutorService executorService;

  public RiskBehaviorRelateResApiMain() {
    this.riskBehaviorAuditIdCacheMap = new ConcurrentHashMap<>();
    this.dataProducingFlag = new AtomicBoolean(false);
    singleApiPolicyBehaviorIdList = StrUtil.split(
        "1010000000000000002,1010000000000000003,1010000000000000009,1010000000000000014,1010000000000000016,1010000000000000017,1010000000000000018,1010000000000000019,1010000000000000020,1010000000000000103",
        ",");
    // 定义定时任务线程池
    ThreadFactory defaultFactory = new ThreadFactoryBuilder().setNamePrefix("risk-behavior-res-api-holder-sink-")
        .setDaemon(true)
        .setUncaughtExceptionHandler((t, e) -> log.warn("行为风险与API资源该关联缓存入库出现未知异常", e)).build();
    this.executorService = Executors.newScheduledThreadPool(1, defaultFactory);
    log.info("维护行为风险与API资源关联关系-构建审计日志ID消费队列 开始");
    RiskBehaviorRelateResApiExceptionHandler exceptionHandler = new RiskBehaviorRelateResApiExceptionHandler();
    ThreadFactory threadFactory = new ThreadFactoryBuilder()
        .setNamePrefix("risk-behavior-res-api-task-disruptor-thread-pool-")
        .setUncaughtExceptionHandler(exceptionHandler)
        .setDaemon(false)
        .build();

    this.auditIdTaskDisruptor = new Disruptor<>(RiskBehaviorRelateResApiEvent::new, 2048, threadFactory,
        ProducerType.SINGLE, new LiteTimeoutBlockingWaitStrategy(1,
        TimeUnit.MINUTES));
    this.auditIdRingBuffer = this.auditIdTaskDisruptor.getRingBuffer();
    this.auditIdTaskDisruptor.setDefaultExceptionHandler(exceptionHandler);

    EventHandler<RiskBehaviorRelateResApiEvent>[] auditIdTaskHandlers = new EventHandler[2];
    Arrays.fill(auditIdTaskHandlers, new RiskBehaviorRelateResApiHandler());
    this.auditIdTaskDisruptor.handleEventsWith(auditIdTaskHandlers);
    log.info("维护行为风险与API资源关联关系-构建审计日志ID消费队列 结束");
    // 开启任务队列
    this.auditIdTaskDisruptor.start();
  }

  /**
   * 异步处理行为风险与API资源可能存在的关联
   *
   * @param riskBehaviorId   行为风险ID
   * @param policyBehaviorId 行为风险策略ID
   * @param auditIdAll       审计日志ID
   *
   * @author zhen.li
   * @date 2024/10/24 15:53
   */
  public void syncHandleOtherRelation(String riskBehaviorId, String policyBehaviorId, List<Long> auditIdAll) {
    // 1、判断当前风险策略是否可能关联多个API
    if (singleApiPolicyBehaviorIdList.contains(policyBehaviorId)) {
      log.debug("当前风险策略 {} 一次只关联一个API，已存在关联关系", policyBehaviorId);
      return;
    }

    // 2、提交任务到队列
    log.debug("维护行为风险与API资源关联关系-推送数据到队列 开始");
    this.dataProducingFlag.set(true);
    RiskBehaviorAuditIdCache riskBehaviorAuditIdCache = this.get(riskBehaviorId);
    try {
      riskBehaviorAuditIdCache.waitLock();
      riskBehaviorAuditIdCache.addAuditIdSet(auditIdAll);
    } catch (Exception e) {
      log.error("维护行为风险与API资源关联关系-异常", e);
    } finally {
      riskBehaviorAuditIdCache.releaseLock();
      this.dataProducingFlag.set(false);
      log.debug("维护行为风险与API资源关联关系-推送数据到队列 结束 数量：{}", auditIdAll.size());
    }
  }

  private RiskBehaviorAuditIdCache get(String riskBehaviorId) {
    return this.riskBehaviorAuditIdCacheMap.compute(riskBehaviorId, (k, v) -> {
      if (v == null) {
        return new RiskBehaviorAuditIdCache(riskBehaviorId);
      }
      return v;
    });
  }

  private void sinkExpiredCachePeriodically() {
    try {
      this.sinkExpiredCache(60_000L);
    } catch (Exception e) {
      log.error("行为风险与API资源关联关系-缓存数据入库异常", e);
    }
  }

  private void sinkAllRiskBehavior() {
    log.info("正在将内存中行为风险相关的审计日志入库");
    this.sinkExpiredCache(-1L);
    log.info("内存中行为风险相关的审计日志入库完成");
  }

  private void sinkExpiredCache(long expireDurationMs) {
    log.debug("缓存的行为风险与审计日志开始扫描入库");
    Iterator<RiskBehaviorAuditIdCache> iterator = this.riskBehaviorAuditIdCacheMap.values().iterator();
    long now = System.currentTimeMillis();

    int riskBehaviorSinkCount = 0;
    while (iterator.hasNext()) {
      RiskBehaviorAuditIdCache auditIdCache = iterator.next();
      if (now - auditIdCache.getCacheCreateTime() >= expireDurationMs) {
        sinkRiskBehaviorAuditIdCache(auditIdCache);
        riskBehaviorSinkCount++;
      }
    }

    if (riskBehaviorSinkCount > 0) {
      log.info("缓存的行为风险与审计日志入库{}条", riskBehaviorSinkCount);
    }
    log.debug("缓存的行为风险与审计日志结束扫描入库");
  }

  private void sinkRiskBehaviorAuditIdCache(RiskBehaviorAuditIdCache auditIdCache) {
    try {
      auditIdCache.waitLock();
      auditIdCache.getCacheAvailable().set(false);
      Set<Long> auditIdSet = auditIdCache.getAuditIdSet();
      this.pushData(auditIdSet, auditIdCache.getRiskBehaviorId());
    } finally {
      auditIdCache.releaseLock();
      this.riskBehaviorAuditIdCacheMap.remove(auditIdCache.getRiskBehaviorId());
    }
  }

  /**
   * 提交任务到队列
   *
   * @param auditIdAll     审计日志ID
   * @param riskBehaviorId 行为风险ID
   *
   * @author zhen.li
   * @date 2024/10/24 15:54
   */
  private void pushData(Set<Long> auditIdAll, String riskBehaviorId) {
    long sequence = this.auditIdRingBuffer.next();
    try {
      RiskBehaviorRelateResApiEvent event = this.auditIdRingBuffer.get(sequence);
      event.setAuditIdAll(auditIdAll);
      event.setRiskBehaviorId(riskBehaviorId);
    } finally {
      this.auditIdRingBuffer.publish(sequence);
    }
  }

  @EventListener(ApplicationStartedEvent.class)
  public void startSinkScheduler() {
    this.executorService.scheduleAtFixedRate(this::sinkExpiredCachePeriodically, 1L, 1L, TimeUnit.MINUTES);
    log.info("行为风险与审计日志ID关联关系缓存定时入库任务已设置");
  }

  /**
   * 监听事件，当ContextClosedEvent事件发生时，执行onShutdown方法
   *
   * @author zhen.li
   * @date 2024/10/24 15:55
   */
  @Order(EventListenerOrders.CLOSE_SINK_ALL_RES)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    // 等待所有的消费数据从数据库读取完毕
    while (this.dataProducingFlag.get())
      ;
    this.executorService.shutdown();
    this.sinkAllRiskBehavior();
    if (this.auditIdTaskDisruptor != null) {
      // 等到所有的数据从队列中消费完毕
      this.auditIdTaskDisruptor.shutdown();
    }
  }

}
