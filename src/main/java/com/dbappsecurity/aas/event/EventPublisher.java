package com.dbappsecurity.aas.event;

import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.utils.TransactionCallbackUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.ErrorHandler;

/**
 * 变更事件发布器
 *
 * @author spike.wang
 * @ClassName EventPublisher.java
 * @createTime 2022/3/24 22:15:00
 */
@Slf4j
@Order
@Component
public class EventPublisher {

  /**
   * 事件派发时默认的异常处理器
   */
  public static final ErrorHandler DEFAULT_ERROR_HANDLER = e -> log.warn("内部事件处理异常", e);

  /**
   * Spring容器的上下文，在第一次发布事件时获取进来，用于事件的发布
   */
  private static ApplicationContext applicationContext;


  private EventPublisher() {
  }

  /**
   * 发布变更事件
   *
   * @param event 发生变化的事件对象
   *
   * @throws IllegalStateException 发布对象过早，Spring容器尚未注入applicationEventPublisher时，不允许发布
   * @author spike.wang
   * @date 2022/3/24 22:32
   */
  public static void publishEvent(Object event) {
    ensurePublisherInit();

    log.debug("正在发布内部变更事件：{}", event);
    EventPublisher.applicationContext.publishEvent(event);
    log.debug("内部变更事件发布完成：{}", event);
  }

  /**
   * 异步发布变更事件。如果当前线程有事务，则等事务结束之后再发布。
   *
   * @param event 发生变化的事件对象
   *
   * @author spike.wang
   * @date 2023/5/30 16:56
   */
  public static void publishEventAsync(Object event) {
    ensurePublisherInit();

    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      log.debug("准备在事务结束后发布内部变更事件：{}", event);
      TransactionCallbackUtil.registerCompletionCallback(() -> publishEventAsyncNow(event));
    } else {
      log.debug("准备异步发布内部变更事件：{}", event);
      publishEventAsyncNow(event);
    }

  }


  private static void publishEventAsyncNow(Object event) {
    TaskExecutor taskExecutor = SpringUtil.getBean(
        TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME,
        TaskExecutor.class);
    taskExecutor.execute(() -> {
      log.debug("开始异步发布内部变更事件：{}", event);
      EventPublisher.applicationContext.publishEvent(event);
      log.debug("内部变更事件异步发布完成：{}", event);
    });
  }

  /**
   * 确定当前Spring事件发布器已经初始化
   *
   * @throws IllegalStateException 当前Spring容器尚未初始化，无法获取发布器实例
   * @author spike.wang
   * @date 2022/3/28 9:49
   */
  private static void ensurePublisherInit() {
    if (EventPublisher.applicationContext == null) {
      try {
        EventPublisher.applicationContext = SpringUtil.getApplicationContext();
        log.debug("事件发布器中 ApplicationContext 已注入");
      } catch (IllegalStateException e) {
        throw new IllegalStateException("Spring容器尚未初始化完成，无法发布事件", e);
      }
    }
  }

}
