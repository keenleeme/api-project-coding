package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.thread.ThreadUtil;
import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.Getter;

/**
 * 资源持久化状态
 *
 * @author spike.wang
 * @ClassName ResPersistenceStatus.java
 * @createTime 2024/3/25 9:57:00
 */
@Getter
public class ResPersistenceStatus implements Serializable {

  /**
   * 资源是否正在入库。这里不用Lock是因为要对外展示boolean类型的状态
   */
  private final AtomicBoolean resPersisting;

  /**
   * 资源上次持久化结束时间
   */
  private Long resLastPersistTime;

  public ResPersistenceStatus() {
    this.resPersisting = new AtomicBoolean(false);
    this.resLastPersistTime = null;
  }

  /**
   * 资源持久化任务锁，锁定成功后则认为当前可以执行持久化任务。锁定成功时记录开始时间，供报错时用于回显执行时长
   *
   * @return boolean true - 可以执行持久化任务，false - 任务正在执行中，不能重复执行
   *
   * @author spike.wang
   * @date 2024/3/25 10:05
   */
  public boolean lockForPersistence() {
    return this.resPersisting.compareAndSet(false, true);
  }

  /**
   * 资源持久化任务锁解锁，只有当已锁定的情况下才能解锁
   *
   * @author spike.wang
   * @date 2024/3/25 10:16
   */
  public void unlockAfterPersistence() {
    if (this.resPersisting.get()) {
      this.resLastPersistTime = System.currentTimeMillis();
    } else {
      //一般存在于开发阶段，正式运行时不会
      throw new IllegalStateException("资源持久化任务锁未锁定，不能解锁");
    }
    this.resPersisting.set(false);
  }

  /**
   * 循环等待直到当前类状态为可持久化状态
   *
   * @param timeout	超时时间值
   * @param unit	超时时间单位
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 15:05
  */
  public void waitUtilCanBePersisted (long timeout, TimeUnit unit) throws ExecutionException, InterruptedException, TimeoutException {
    CompletableFuture.runAsync(() -> {
      while (this.resPersisting.get()) {
        ThreadUtil.sleep(100);
      }
    }).get(timeout,unit);
  }
}
