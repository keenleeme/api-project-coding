package com.dbappsecurity.aas.module.log.streaming.disruptor.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 富化的告警日志事件处理器
 *
 * @author spike.wang
 * @ClassName EnrichedAlarmLogHandler.java
 * @createTime 2022/5/19 20:34:00
 */
@Slf4j
@Component
public class EnrichedAlarmLogHandler extends AbstractLogHandler<AlarmLogEvent, IAlarmLogConsumer> {

  public EnrichedAlarmLogHandler(
      @Autowired(required = false) List<IAlarmLogConsumer> alarmLogConsumerList, AppConfig appConfig) {
    super(wrapConsumers(alarmLogConsumerList), appConfig.getStreaming().getExecutionWarnTime());
  }

  private static List<IAlarmLogConsumer> wrapConsumers(List<IAlarmLogConsumer> list) {
    if (CollectionUtil.isEmpty(list)) {
      return CollectionUtil.newArrayList();
    }
    // 过滤出当前topic的消费者
    List<IAlarmLogConsumer> filtered = list.stream()
        .filter(consumer -> {
          LogTopicType ann = AnnotationUtils.findAnnotation(consumer.getClass(), LogTopicType.class);
          return Arrays.asList(ann.value()).contains("log.alarm.enriched");
        })
        .collect(Collectors.toList());

    // 查找恒脑消费者位置
    int hengnaoIndex = -1;
    for (int i = 0; i < filtered.size(); i++) {
      if (filtered.get(i).getClass().getSimpleName().contains("Hengnao")) {
        hengnaoIndex = i;
        break;
      }
    }

    // 如果没找到或者已经是最后一个，不需要异步拆分
    if (hengnaoIndex == -1) {
      return filtered;
    }

    // 拆分：恒脑之前的同步执行，恒脑及之后的异步执行
    List<IAlarmLogConsumer> syncConsumers = new ArrayList<>(filtered.subList(0, hengnaoIndex));
    List<IAlarmLogConsumer> asyncConsumers = new ArrayList<>(filtered.subList(hengnaoIndex, filtered.size()));

    log.info("告警日志消费优化：同步消费者={}，异步消费者={}", 
        syncConsumers.stream().map(c -> c.getClass().getSimpleName()).collect(Collectors.joining(",")),
        asyncConsumers.stream().map(c -> c.getClass().getSimpleName()).collect(Collectors.joining(",")));

    // 添加异步代理消费者
    syncConsumers.add(new AsyncProxyConsumer(asyncConsumers));
    return syncConsumers;
  }

  @Override
  protected void acceptLog(IAlarmLogConsumer consumer, AlarmLogEvent logEvent) {
    consumer.acceptAlarmLog(logEvent);
  }

  @PreDestroy
  public void destroy() {
    if (this.logConsumers != null) {
      for (IAlarmLogConsumer consumer : this.logConsumers) {
        if (consumer instanceof AsyncProxyConsumer asyncProxyConsumer) {
          asyncProxyConsumer.shutdown();
        }
      }
    }
  }

  /**
   * 异步代理消费者
   */
  static class AsyncProxyConsumer implements IAlarmLogConsumer {

    private final List<IAlarmLogConsumer> delegates;
    private final ExecutorService executor;

    public AsyncProxyConsumer(List<IAlarmLogConsumer> delegates) {
      this.delegates = delegates;
      // 核心线程2，最大线程5，队列100000,队列满则丢弃老数据，避免阻塞主流程
      this.executor = new ThreadPoolExecutor(
          2, 5, 60L, TimeUnit.SECONDS,
          new LinkedBlockingQueue<>(100_000),
          new ThreadFactoryBuilder().setNameFormat("alarm-log-async-%d").build(),
          new ThreadPoolExecutor.DiscardOldestPolicy()
      );
    }

    @Override
    public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
      try {
        // 必须深拷贝，因为主线程会重置 event
        AlarmLogEvent copy = alarmLogEvent.copy();
        executor.submit(() -> {
          for (IAlarmLogConsumer delegate : delegates) {
            try {
              delegate.acceptAlarmLog(copy);
            } catch (Exception e) {
              log.error("异步消费告警日志失败: consumer={}", delegate.getClass().getSimpleName(), e);
            }
          }
        });
      } catch (Exception e) {
        log.error("提交异步告警日志任务失败", e);
      }
    }

    public void shutdown() {
      if (executor != null && !executor.isShutdown()) {
        executor.shutdown();
      }
    }
  }
}
