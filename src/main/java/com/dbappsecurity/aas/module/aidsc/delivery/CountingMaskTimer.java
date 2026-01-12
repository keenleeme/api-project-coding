package com.dbappsecurity.aas.module.aidsc.delivery;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;

/**
 * 计数屏蔽时间器
 * <br>
 * 记录连续异常次数，实现自动屏蔽指定时间功能
 *
 * @author stream.shen
 * @ClassName CountingMaskTimer.java
 * @createTime 2024/7/29 20:03:00
 */
@Slf4j
public class CountingMaskTimer {

  private final String monitoringObjectName;

  private long blockBeginTimestamp = 0L;

  private final Duration blockDuration;

  private final Integer exceptionTimes;

  private final AtomicInteger blockLogsCounter = new AtomicInteger(0);

  private final AtomicInteger exceptionTimesCounter = new AtomicInteger(0);

  private final AtomicBoolean blockSend = new AtomicBoolean(false);

  public CountingMaskTimer(String monitoringObjectName,AidscYmlDeliveryConfig config) {
    this.monitoringObjectName = monitoringObjectName;
    this.blockDuration = config.getBlockDuration();
    this.exceptionTimes = config.getExceptionTimes();
  }

  /**
   * 增加异常计数
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/7/29 20:19
  */
  public void increaseExceptionTimes() {
    int exceptionCount = this.exceptionTimesCounter.incrementAndGet();
    if (exceptionCount >= this.exceptionTimes) {
      this.markBlocked();
    }
  }

  /**
   * 清空异常计数
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/7/29 20:18
  */
  public void clearExceptionTimes(){
    this.exceptionTimesCounter.set(0);
  }

  /**
   * 增加此接收端跳过的日志计数
   *
   * @return void
   * @author stream.shen
   * @date 2024/7/29 20:18
  */
  public void increaseBlockLogs(){
    this.blockLogsCounter.incrementAndGet();
  }

  /**
   * 把此接收端标记为已屏蔽
   *
   * @return void
   * @author stream.shen
   * @date 2024/7/29 20:15
  */
  public void markBlocked(){
    if (!this.blockSend.get()) {
      //此处可能有瞬间的线程安全问题，可能会同时更新多次，但此处只是内部的保护屏蔽逻辑，时间多个几毫秒对业务无实际影响，对数据的一致性要求不高
      this.blockBeginTimestamp = System.currentTimeMillis();
      boolean updateStateSuccess = this.blockSend.compareAndSet(false, true);
      if (updateStateSuccess) {
        log.warn("{}出现连续{}次异常，暂时屏蔽此接收端{}秒，以免影响整体处理速度",
            this.monitoringObjectName, this.exceptionTimes, this.blockDuration.toSeconds());
      }
    }
  }

  /**
   * 把此接收端解除屏蔽
   *
   * @return int 在屏蔽期间此接收端已跳过的日志数量
   * @author stream.shen
   * @date 2024/7/29 20:07
  */
  private int markUnblocked(){
    int blockLogsCount = 0;
    if (this.blockSend.get()) {
      boolean updateStateSuccess = this.blockSend.compareAndSet(true, false);
      if (updateStateSuccess) {
        //此处可能有瞬间的线程安全问题，但此处只是内部的保护屏蔽逻辑，打印出来的数量不会入库，对数据的一致性要求不高
        blockLogsCount = this.blockLogsCounter.getAndSet(0);
        this.exceptionTimesCounter.set(0);
      }
    }
    return blockLogsCount;
  }

  /**
   * 此接收端是否已被屏蔽
   *
   * @return boolean true - 此接收端被屏蔽，false - 此接收端未被屏蔽
   * @author stream.shen
   * @date 2024/7/29 20:07
  */
  public boolean isBlocked(){
    boolean blocking = this.blockSend.get();
    if (blocking) {
      long now = System.currentTimeMillis();
      long blockedMs = now - this.blockBeginTimestamp;
      if (blockedMs > this.blockDuration.toMillis()) {
        //屏蔽时间已到，放行
        blocking = false;
        int skipLogs = this.markUnblocked();
        if (skipLogs > 0) {
          log.info("{}曾因连续多次异常而被暂时屏蔽，本次屏蔽期间有{}条日志跳过发送，现在尝试重连", this.monitoringObjectName, skipLogs);
        }
      }
    }
    return blocking;
  }

}
