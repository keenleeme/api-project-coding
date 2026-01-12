package com.dbappsecurity.aas.module.resources.collect.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.finder.CharFinder;
import cn.hutool.core.text.split.SplitIter;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * 资源增量信息统一抽象
 *
 * @author spike.wang
 * @ClassName AbsResIncrement.java
 * @createTime 2024/2/23 15:31:00
 */
public abstract class AbsResIncrement {

  /**
   * 用于分配信号量的数量，不走Integer.MAX_VALUE为了避免溢出判断导致Error抛出。10亿的信号量绝对够日常使用
   */
  private static final int SEMAPHORE_MAX_PERMITS = Integer.MAX_VALUE / 2;


  /**
   * 引用信号量，用于标记当前是否有线程正在使用
   */
  private final Semaphore refSemaphore;

  protected AbsResIncrement() {
    this.refSemaphore = new Semaphore(SEMAPHORE_MAX_PERMITS);
  }

  /**
   * 标记为正在使用，即正在被消费线程更新
   *
   * @return boolean true - 标记成功，false - 标记失败，应重新获取
   *
   * @author spike.wang
   * @date 2024/3/13 21:22
   */
  public boolean markForUse() {
    return this.refSemaphore.tryAcquire();
  }

  /**
   * 释放正在使用的状态，当前已不被消费线程更新
   *
   * @author spike.wang
   * @date 2024/3/13 21:22
   */
  public void release() {
    this.refSemaphore.release();
  }

  /**
   * 标记为正在入库。申请超大许可把信号量占满，如果成功，则说明当前缓存已不被消费线程引用。此信号量不再释放，入库完成后即丢弃对象
   *
   * @param timeout  超时时间数值
   * @param timeUnit 超时时间单位
   *
   * @return boolean true - 标记成功，false - 标记失败，超时时间已到
   *
   * @author spike.wang
   * @date 2024/3/13 21:24
   */
  public boolean markForPersist(long timeout, TimeUnit timeUnit) throws InterruptedException {
    if (this.refSemaphore.availablePermits() == 0) {
      //如果信号量一个可用的许可都没有，说明之前已经申请了超大许可把信号量占满了，说明之前已经标记为正在入库了，此时直接认为标记成功
      return true;
    }
    return this.refSemaphore.tryAcquire(SEMAPHORE_MAX_PERMITS, timeout, timeUnit);
  }

  /**
   * 把增量数据增加到已有的集合中
   *
   * @param newElementCollection 增量数据
   * @param fullSet              已有的数据集合
   *
   * @author spike.wang
   * @date 2024/3/13 21:25
   */
  protected static <T> void addToSet(Collection<T> newElementCollection, Set<T> fullSet) {
    if (CollUtil.isNotEmpty(newElementCollection)) {
      fullSet.addAll(newElementCollection);
    }
  }

  /**
   * 把单条增量数据增加到已有的集合中
   *
   * @param newElement 单条增量数据
   * @param fullSet    已有的数据集合
   *
   * @author spike.wang
   * @date 2024/3/13 21:25
   */
  protected static <T> void addToSet(T newElement, Set<T> fullSet) {
    if (newElement != null) {
      fullSet.add(newElement);
    }
  }


  /**
   * 合并被逗号连接的Set集合。合并后的Set也使用逗号连接
   *
   * @param incrementalSet    被合并的增量集合
   * @param existingJoinedSet 原始的用逗号连接的集合
   *
   * @return java.lang.String 合并之后的被逗号连接的集合，如果增量集合为空，则返回null
   *
   * @author spike.wang
   * @date 2024/2/20 11:13
   */
  protected static String mergeJoinedSet(Set<String> incrementalSet, String existingJoinedSet) {
    if (incrementalSet.isEmpty()) {
      return null;
    }

    Set<String> mergedSet = new TreeSet<>();
    if (existingJoinedSet != null) {
      SplitIter existingJoinedSetSplitIter = new SplitIter(existingJoinedSet, new CharFinder(',', false), -1, true);
      while (existingJoinedSetSplitIter.hasNext()) {
        String existingElement = existingJoinedSetSplitIter.next();
        mergedSet.add(existingElement);
      }
    }

    mergedSet.addAll(incrementalSet);

    return CollUtil.join(mergedSet, ",");
  }

  /**
   * 根据时间戳和LocalDateTime获取最新的时间，取二者最大值，用于把内存中的时间与数据库中的时间对比更新
   *
   * @param aTimestamp  一个时间戳
   * @param anotherTime 另一个LocalDateTime
   *
   * @return java.time.LocalDateTime 两个时间的最大值
   *
   * @author spike.wang
   * @date 2024/3/13 21:26
   */
  protected static LocalDateTime getNewestTime(long aTimestamp, LocalDateTime anotherTime) {
    LocalDateTime newActiveTime = LocalDateTimeUtil.of(aTimestamp);

    if (anotherTime != null && newActiveTime.isBefore(anotherTime)) {
      return anotherTime;
    }

    return newActiveTime;
  }


}
