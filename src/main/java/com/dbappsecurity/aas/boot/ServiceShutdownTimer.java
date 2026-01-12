package com.dbappsecurity.aas.boot;

import java.time.Duration;
import java.util.Timer;
import java.util.TimerTask;
import lombok.extern.slf4j.Slf4j;

/**
 * 服务关闭的计时器，服务关闭时，如果长时间没有关闭成功，则强行关闭
 *
 * @author spike.wang
 * @ClassName ServiceShutdownTimer.java
 * @createTime 2021/11/25 11:21:00
 */
@Slf4j
public class ServiceShutdownTimer extends TimerTask {

  /**
   * JVM关闭时的回调线程
   */
  private static final Thread HOOK_THREAD = new Thread(() -> new ServiceShutdownTimer().startTimer());
  /**
   * 强行关闭之前最大等待多长时间：10分钟
   */
  private static long haltWaitTimeMs = Duration.ofMinutes(10L).toMillis();

  /**
   * 等待关闭时，等待开始时的时间戳
   */
  private long waitStartTimestamp;

  private ServiceShutdownTimer() {
  }

  /**
   * 注册关闭回调线程，如果JVM关闭时超过10分钟依然没有关闭成功，则强行关闭
   *
   * @author spike.wang
   * @date 2021/11/25 11:46
   */
  public static void register() {
    Runtime.getRuntime().addShutdownHook(HOOK_THREAD);
  }

  /**
   * 开始计时，当JVM关闭超过10分钟依然没有成功时，强行关闭进程
   *
   * @author spike.wang
   * @date 2021/11/25 11:46
   */
  private void startTimer() {
    this.waitStartTimestamp = System.currentTimeMillis();
    new Timer(ServiceShutdownTimer.class.getSimpleName(), true)
        .schedule(this, haltWaitTimeMs);
  }


  @Override
  public void run() {
    long now = System.currentTimeMillis();
    log.warn("服务已经等待{}ms没有正常关闭，强行关闭服务", now - waitStartTimestamp);
    //halt方法强行杀死进程，无视任何shutdown hook
    Runtime.getRuntime().halt(1);
  }
}
