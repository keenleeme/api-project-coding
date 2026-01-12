package com.dbappsecurity.aas.module.risk.fragility.collect.v2;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import java.io.Serial;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

/**
 * 脆弱性风险的池化资源
 *
 * @author zhen.li
 * @ClassName RiskFragilityCache.java
 * @date 2023/8/21 14:11
 */
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class RiskFragilityCache extends RiskFragility {

  @Serial
  private static final long serialVersionUID = 7959277415452265882L;

  private final transient Lock sinkLock;

  private transient Long activeTimestamp;

  @Getter
  private final transient long cacheCreateTime;

  @Getter
  private final transient AtomicBoolean cacheAvailable;

  public RiskFragilityCache(RiskFragility riskFragility) {
    BeanUtils.copyProperties(riskFragility, this);
    this.sinkLock = new ReentrantLock();
    this.cacheAvailable = new AtomicBoolean(true);
    this.cacheCreateTime = System.currentTimeMillis();
    this.activeTimestamp = this.initActiveTimestamp();
  }

  private long initActiveTimestamp() {
    return LocalDateTimeUtil.toEpochMilli(this.getLastActiveTime());
  }

  /**
   * 刷新活跃时间。取此行为风险的活跃时间与入参的活跃时间的最大值
   *
   * @param eventTime 告警日志的时间
   *
   * @author zhen.li
   * @date 2023/8/21 14:11
   */
  public void refreshActiveTime(Long eventTime) {
    this.activeTimestamp = Math.max(this.activeTimestamp, TimeUnit.MICROSECONDS.toMillis(eventTime));
  }

  private void saveActiveTimestamp() {
    this.setLastActiveTime(LocalDateTimeUtil.of(this.activeTimestamp));
  }

  /**
   * 加锁，如果当前对象被别的逻辑占用，则一直等待，直到锁释放
   *
   * @return boolean true - 当前对象可用，false - 当前对象已被其他逻辑标记为不可用
   *
   * @author zhen.li
   * @date 2023/8/21 14:10
   */
  boolean waitLock() {
    this.sinkLock.lock();

    boolean available = this.cacheAvailable.get();
    if (!available) {
      this.sinkLock.unlock();
    }

    return available;
  }

  /**
   * 释放锁
   *
   * @author zhen.li
   * @date 2023/8/21 14:11
   */
  public void releaseLock() {
    this.sinkLock.unlock();
  }

  void hookBeforeSave() {
    this.saveActiveTimestamp();
  }

}
