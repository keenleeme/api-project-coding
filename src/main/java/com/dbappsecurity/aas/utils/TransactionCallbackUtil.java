package com.dbappsecurity.aas.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 事务提交之后的回调注册工具，用于注册进TransactionSynchronizationManager，并提供Lambda写法。
 *
 * 一些操作要在事务提交之后执行，比如发送kafka消息、发送事件通知等。
 *
 * @author spike.wang
 * @ClassName TransactionCommitCallback.java
 * @createTime 2022/8/8 15:33:00
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransactionCallbackUtil {


  /**
   * 注册事务提交之后的回调
   *
   * @param callback 回调函数，在事务提交之后执行
   *
   * @throws IllegalStateException 当前线程未开启事务
   * @author spike.wang
   * @date 2022/8/9 11:17
   */
  public static void registerCommitCallback(Runnable callback) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      registerCallback(TransactionSynchronization.STATUS_COMMITTED, callback);
      log.debug("事务提交回调已注册");
    } else {
      throw new IllegalStateException("当前线程未开启事务，无法注册事务提交回调");
    }
  }

  /**
   * 注册事务回滚之后的回调
   *
   * @param callback 回调函数，在事务回滚之后执行
   *
   * @throws IllegalStateException 当前线程未开启事务
   * @author spike.wang
   * @date 2022/8/9 11:38
   */
  public static void registerRollbackCallback(Runnable callback) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      registerCallback(TransactionSynchronization.STATUS_ROLLED_BACK, callback);
      log.debug("事务回滚回调已注册");
    } else {
      throw new IllegalStateException("当前线程未开启事务，无法注册事务回滚回调");
    }
  }

  /**
   * 注册事务结束之后的回调。事务的提交或回滚均会触发
   *
   * @param callback 回调函数，在事务结束之后执行
   *
   * @throws IllegalStateException 当前线程未开启事务
   * @author spike.wang
   * @date 2023/5/18 10:01
   */
  public static void registerCompletionCallback(Runnable callback) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      registerCallback(null, callback);
      log.debug("事务完成回调已注册");
    } else {
      throw new IllegalStateException("当前线程未开启事务，无法注册事务完成回调");
    }
  }

  /**
   * 注册事务状态下的回调
   *
   * @param expectStatus 期望注册的事务状态，可以为空，空值代表所有状态均可执行
   * @param callback     回调函数
   *
   * @author spike.wang
   * @date 2022/8/9 11:42
   * @see TransactionSynchronization#STATUS_COMMITTED
   * @see TransactionSynchronization#STATUS_ROLLED_BACK
   * @see TransactionSynchronization#STATUS_UNKNOWN
   */
  private static void registerCallback(Integer expectStatus, Runnable callback) {
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
      @Override
      public void afterCompletion(int status) {
        if (expectStatus == null || status == expectStatus) {
          callback.run();
        }
      }
    });
  }


}
