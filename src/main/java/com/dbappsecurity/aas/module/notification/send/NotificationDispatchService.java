package com.dbappsecurity.aas.module.notification.send;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.service.NotificationLogService;
import com.dbappsecurity.aas.utils.FutureUtil;
import com.google.common.util.concurrent.RateLimiter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 通知发送服务
 *
 * @author spike.wang
 * @ClassName NotificationSendService.java
 * @createTime 2022/7/11 20:24:00
 */
@Slf4j
@Service
public class NotificationDispatchService implements Runnable {

  private final NotificationLogService notificationLogService;

  /**
   * 异步发送线程池
   */
  private final ThreadPoolExecutor sendExecutor;

  /**
   * 分发任务当前运行标识
   */
  private final AtomicBoolean dispatchTaskRunning;

  /**
   * 扫描发送任务时的限速器
   */
  private final RateLimiter scanRateLimiter;

  /**
   * 每一种发送服务支持的发送渠道的对应关系，key为发送渠道字符串，value为通知服务实例
   */
  private final Map<String, INotificationChannel> serviceSupportChannelMapping;

  public NotificationDispatchService(NotificationLogService notificationLogService,
      List<INotificationChannel> sendServices, AppConfig appConfig) {
    this.notificationLogService = notificationLogService;
    this.sendExecutor = this.initThreadPool(sendServices);
    this.dispatchTaskRunning = new AtomicBoolean(false);
    this.serviceSupportChannelMapping = this.initSendServiceSupportChannelMapping(sendServices);
    double scanRate = appConfig.getNotification().getScanMaxQps().doubleValue();
    this.scanRateLimiter = RateLimiter.create(scanRate);
  }

  /**
   * 初始化异步发送线程池
   *
   * @param sendServices 扫描到的所有的发送服务
   *
   * @return java.util.concurrent.ThreadPoolExecutor 构建出的线程池，期望每个服务一个线程，用完即销毁
   *
   * @author spike.wang
   * @date 2022/7/13 14:07
   */
  private ThreadPoolExecutor initThreadPool(List<INotificationChannel> sendServices) {
    //线程数量 = 发送服务数量 + 1。1是分发任务的线程，用来扫描日志并完成调度
    int threadCount = sendServices.size() + 1;

    ThreadFactory threadFactory = ThreadFactoryBuilder.create()
        .setNamePrefix("notification-send-")
        .build();

    //预期发送数量并不频繁，发送服务线程太多常驻没有太大的意义，所以经过2次扫描周期之后如果还没有发送任务，发送服务线程直接停掉。
    //这里核心线程只保留一个，即调度线程，只有这个线程是需要长期运行。注意这里不能使用Spring自带的异步任务线程池，因为可能长期占用发送任务线程
    return new ThreadPoolExecutor(1, threadCount, 60, TimeUnit.SECONDS,
        new SynchronousQueue<>(), threadFactory,
        new CallerRunsPolicy());
  }

  /**
   * 初始化发送服务支持的渠道与服务实例的对应关系
   *
   * @param sendServices 扫描到的发送服务列表
   *
   * @return java.util.Map<java.lang.String,
      * com.dbappsecurity.aas.module.notification.send.INotificationSendService> 发送渠道与服务实例的对应关系
   *
   * @author spike.wang
   * @date 2022/7/13 14:14
   */
  private Map<String, INotificationChannel> initSendServiceSupportChannelMapping(
      List<INotificationChannel> sendServices) {
    return sendServices.stream()
        .collect(Collectors.toMap(INotificationChannel::getSupportChannel, Function.identity()));
  }

  /**
   * 服务启动时，把所有的“发送中”的日志重置成“排队中”，避免上次意外重启导致的消息发送到一半未发送成功的问题。 这里可能导致消息发送重复，即上次发出去了但还没来得及修改状态，程序就崩溃了，这次重启之后又发一次。
   * 这里想法是宁滥勿缺，宁愿让告警多发一次，也尽量避免客户说我们没发出去。
   *
   * @author spike.wang
   * @date 2022/7/13 14:15
   */
  @EventListener(ApplicationStartedEvent.class)
  public void resetAllSendingLog() {
    this.notificationLogService.ignoreInvalidLog();
    this.notificationLogService.resetAllSendingLog();
  }

  /**
   * 确保通知分发调度任务处于开启的状态。这里是事件驱动 + 时间驱动，当有通知事件时，这里会触发一下，即使没有事件，每30s也会触发一下，让程序至少扫一次表。
   *
   * 事件驱动的原因：告警产生时，第一时间去响应，去发送。时间驱动的原因：出现故障，或人工维护了通知日志表，程序能扫描到这条记录进行重发，实现自动恢复。
   *
   * @author spike.wang
   * @date 2022/7/13 14:18
   */
  @Scheduled(fixedDelay = 30L, initialDelay = 10L, timeUnit = TimeUnit.SECONDS)
  @EventListener(NotificationLog.class)
  public void ensureNotificationTaskOpen() {
    if (dispatchTaskRunning.get()) {
      //分发任务如果当前已开启，则无动作
      log.trace("通知分发任务已经在执行中");
      return;
    }
    if (!dispatchTaskRunning.compareAndSet(false, true)) {
      log.trace("通知分发任务已被其他线程开启");
      return;
    }

    log.trace("通知分发任务开启中");
    this.sendExecutor.submit(this);
    log.trace("通知分发任务已开启");
  }


  @Override
  public void run() {
    while (dispatchTaskRunning.get()) {
      //限速逻辑，防止扫的过快导致数据库压力猛增
      this.scanRateLimiter.acquire();
      //每种发送渠道都扫描出一条日志出来，交给各个发送任务进行发送
      List<NotificationLog> queuingLogPerChannel;
      try {
        queuingLogPerChannel = this.notificationLogService.getQueuingLogPerChannel();
      } catch (Exception e) {
        log.warn("获取排队中的通知失败", e);
        queuingLogPerChannel = Collections.emptyList();
      }
      log.debug("通知分发调度扫描出来{}条通知", queuingLogPerChannel.size());
      if (CollUtil.isEmpty(queuingLogPerChannel)) {
        //任务列表为空，说明短时间内没有通知进来，直接退出发送逻辑，赶紧释放资源
        dispatchTaskRunning.set(false);
        continue;
      }

      List<Future<?>> futureList = queuingLogPerChannel.stream()
          //锁定每一条任务，锁定成功的才能发送
          .filter(this::lockNotificationLog)
          //异步发送并更新通知状态，获取future，后面再统一等待发送完毕
          .map(this::dispatchNotificationAsync)
          .collect(Collectors.toList());

      //现在各个发送服务已经在发送中，等待全部发送完毕，异常由各个发送逻辑内部处理
      //这里时间就仅仅等待而已，不做“提前获取下一批数据”等类似的内容，因为发送服务中可能因为触发了限流而暂缓发送，此时这条通知就不做任何动作，并且期望下次再扫描时依然能扫到这条
      FutureUtil.waitQuietly(futureList);
    }
    //没有待发送的通知了直接退
    log.trace("通知分发任务已退出");
    this.dispatchTaskRunning.set(false);
  }

  /**
   * 把通知日志的状态锁定为发送中
   *
   * @param notificationLog 待更新的通知日志
   *
   * @return boolean true - 锁定成功，false - 锁定更新失败，数据可能已经被其他线程修改
   *
   * @author spike.wang
   * @date 2022/7/13 14:41
   */
  private boolean lockNotificationLog(NotificationLog notificationLog) {
    NotificationStatusEnum newStatus = NotificationStatusEnum.SENDING;
    boolean lockSuccess;
    try {
      lockSuccess = this.notificationLogService.compareAndSetStatus(notificationLog, newStatus);
    } catch (Exception e) {
      log.warn("通知日志{}的状态锁定为发送中失败", notificationLog.getNotificationLogId(), e);
      lockSuccess = false;
    }
    log.debug("已完成通知日志{}的锁定，结果{}", notificationLog.getNotificationLogId(), lockSuccess);

    if (lockSuccess) {
      notificationLog.setNotificationSendStatus(newStatus);
    }

    return lockSuccess;
  }

  /**
   * 异步分发通知消息发送任务
   *
   * @param notificationLog 待处理的通知
   *
   * @return java.util.concurrent.Future<?> 通知消息异步分发产生的可供跟踪的future
   *
   * @author spike.wang
   * @date 2022/7/13 15:02
   */
  private Future<?> dispatchNotificationAsync(NotificationLog notificationLog) {
    String notificationChannel = notificationLog.getNotificationChannel();
    INotificationChannel sendService = this.serviceSupportChannelMapping.get(notificationChannel);
    if (sendService == null) {
      this.markNotificationFailed(notificationLog, "不支持发送渠道" + notificationChannel);
      return CompletableFuture.completedFuture(null);
    }

    return this.sendExecutor.submit(() -> {
      try {
        sendService.send(notificationLog);
        this.notificationLogService.updateById(notificationLog);
      } catch (Exception e) {
        log.warn("通知发送出现其他异常，已跳过此条通知", e);
        this.markNotificationFailed(notificationLog, "其他异常");
      }
    });
  }

  /**
   * 把通知消息标记为发送失败，用于分发逻辑中的异常处理。发送逻辑中出现异常自己修改通知实体类的属性，不使用此方法
   *
   * @param notificationLog 待处理的通知消息
   * @param reason          失败原因
   *
   * @author spike.wang
   * @date 2022/7/13 15:03
   */
  private void markNotificationFailed(NotificationLog notificationLog, String reason) {
    notificationLog.setNotificationSendStatus(NotificationStatusEnum.FAILED)
        .setNotificationSendResult(reason)
        .setNotificationRequestDetail(null)
        .setNotificationResponseDetail(null);
    try {
      this.notificationLogService.updateById(notificationLog);
    } catch (Exception e) {
      //无法把状态更新为失败，可能是数据库连不上，也只能暂时抛弃，下次依然可能扫到这条，但这种情况一时半会没有好办法
      log.warn("无法把通知日志的状态标记为发送失败，已忽略此条通知", e);
    }
  }


}
