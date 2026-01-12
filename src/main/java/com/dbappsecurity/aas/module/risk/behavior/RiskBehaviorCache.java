package com.dbappsecurity.aas.module.risk.behavior;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

/**
 * 行为风险的池化资源
 *
 * @author stream.shen
 * @ClassName RiskBehaviorCache.java
 * @createTime 2023/7/4 15:13:00
 */
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class RiskBehaviorCache extends RiskBehavior {

  private final transient Lock sinkLock;

  @Setter
  @Getter
  private String riskBehaviorBodyInfoStr;

  private final transient AtomicLong riskBehaviorHitCounter;

  private final transient AtomicLong riskBehaviorDataTagNumCounter;

  private final transient Set<String> reqDataTagNameSet;

  private final transient Set<String> rspDataTagNameSet;

  private transient Long activeTimestamp;

  @Getter
  private final transient long cacheCreateTime;

  @Getter(AccessLevel.PACKAGE)
  private final transient AtomicBoolean cacheAvailable;

  public RiskBehaviorCache(RiskBehavior riskBehavior) {
    BeanUtils.copyProperties(riskBehavior, this);
    this.setRiskBehaviorBodyInfo(null);
    this.sinkLock = new ReentrantLock();
    this.cacheAvailable = new AtomicBoolean(true);
    this.cacheCreateTime = System.currentTimeMillis();
    this.reqDataTagNameSet = this.initReqDataTagNameSet();
    this.rspDataTagNameSet = this.initRspDataTagNameSet();
    this.riskBehaviorHitCounter = this.initRiskBehaviorHitCounter();
    this.riskBehaviorDataTagNumCounter = this.initRiskBehaviorDataTagNumCounter();
    this.activeTimestamp = this.initActiveTimestamp();
  }

  private Set<String> initReqDataTagNameSet(){
    String reqDataTagName = this.getRiskBehaviorReqDataTagName();
    if(CharSequenceUtil.isNotEmpty(reqDataTagName)){
      List<String> dataTagNameList = CharSequenceUtil.split(reqDataTagName,",");
      return new TreeSet<>(dataTagNameList);
    }else {
      return new TreeSet<>();
    }
  }

  private Set<String> initRspDataTagNameSet(){
    String rspDataTagName = this.getRiskBehaviorRspDataTagName();
    if(CharSequenceUtil.isNotEmpty(rspDataTagName)){
      List<String> dataTagNameList = CharSequenceUtil.split(rspDataTagName,",");
      return new TreeSet<>(dataTagNameList);
    }else {
      return new TreeSet<>();
    }
  }

  private AtomicLong initRiskBehaviorHitCounter(){
    return new AtomicLong(this.getRiskBehaviorHitNum());
  }
  private AtomicLong initRiskBehaviorDataTagNumCounter(){
    return new AtomicLong(this.getRiskBehaviorDataTagNum());

  }

  private long initActiveTimestamp(){
    return LocalDateTimeUtil.toEpochMilli(this.getLastActiveTime());
  }

  /**
   * 增加请求数据标签名称
   *
   * @param dataTagNames 数据标签名称
   *
   * @author spike.wang
   * @date 2023/5/17 15:28
   */
  public void addReqDataTagNames(Collection<String> dataTagNames) {
    if(CollUtil.isNotEmpty(dataTagNames)){
      this.reqDataTagNameSet.addAll(dataTagNames);
    }
  }

  /**
   * 增加返回数据标签名称
   *
   * @param dataTagNames	数据标签名称
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/6/1 11:00
   */
  public void addRspDataTagNames(Collection<String> dataTagNames) {
    if(CollUtil.isNotEmpty(dataTagNames)){
      this.rspDataTagNameSet.addAll(dataTagNames);
    }
  }

  /**
   * 刷新活跃时间。取此行为风险的活跃时间与入参的活跃时间的最大值
   *
   * @param eventTime 告警日志的时间
   *
   * @author spike.wang
   * @date 2023/5/17 15:28
   */
  public void refreshActiveTime(Long eventTime) {
    this.activeTimestamp = Math.max(this.activeTimestamp, TimeUnit.MICROSECONDS.toMillis(eventTime));
  }

  /**
   * 增加行为访问量
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/7/5 19:12
  */
  public void increaseRiskBehaviorHitNum(){
    this.riskBehaviorHitCounter.incrementAndGet();
  }

  public void addRiskBehaviorDataTagNum(long num){
    this.riskBehaviorDataTagNumCounter.addAndGet(num);
  }

  private void saveReqDataTagNameString() {
    String dataTagName = CharSequenceUtil.join(",", this.reqDataTagNameSet);
    this.setRiskBehaviorReqDataTagName(dataTagName);
  }

  private void saveRspDataTagNameString(){
    String dataTagName = CharSequenceUtil.join(",", this.rspDataTagNameSet);
    this.setRiskBehaviorRspDataTagName(dataTagName);
  }

  private void saveActiveTimestamp() {
    this.setLastActiveTime(LocalDateTimeUtil.of(this.activeTimestamp));
  }

  private void saveRiskBehaviorHitNum(){
    this.setRiskBehaviorHitNum(this.riskBehaviorHitCounter.get());
  }

  private void saveRiskBehaviorDataTagNum(){
    this.setRiskBehaviorDataTagNum(this.riskBehaviorDataTagNumCounter.get());
  }

  /**
   * 加锁，如果当前对象被别的逻辑占用，则一直等待，直到锁释放
   *
   * @return boolean true - 当前对象可用，false - 当前对象已被其他逻辑标记为不可用
   *
   * @author spike.wang
   * @date 2023/6/25 10:50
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
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/7/5 17:47
   */
  public void releaseLock(){
    this.sinkLock.unlock();
  }

  void hookBeforeSave(){
    this.setRiskBehaviorBodyInfo(null);
    this.saveReqDataTagNameString();
    this.saveRspDataTagNameString();
    this.saveActiveTimestamp();
    this.saveRiskBehaviorHitNum();
    this.saveRiskBehaviorDataTagNum();

  }

}
