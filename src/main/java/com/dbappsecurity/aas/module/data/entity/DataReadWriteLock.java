package com.dbappsecurity.aas.module.data.entity;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.ReadLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.WriteLock;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据读写锁
 *
 * @author spike.wang
 * @ClassName DataReadWriteLock.java
 * @createTime 2022/7/27 15:02:00
 */
@Slf4j
class DataReadWriteLock {

  /**
   * 读写锁实体
   */
  private final ReentrantReadWriteLock readWriteLock;

  /**
   * 锁名称
   */
  private final String lockName;


  DataReadWriteLock(String lockName) {
    this.readWriteLock = new ReentrantReadWriteLock();
    this.lockName = lockName;
  }

  /**
   * 锁定读锁
   *
   * @return boolean 读锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:53
   */
  public boolean lockRead() {
    ReadLock readLock = readWriteLock.readLock();
    @SuppressWarnings("java:S2222") //读锁在后续的业务逻辑中释放
    boolean lockSuccess = readLock.tryLock();
    if (lockSuccess) {
      log.info("{}读锁已上锁", lockName);
    }

    return lockSuccess;
  }

  /**
   * 锁定写锁
   *
   * @return boolean 写锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:54
   */
  public boolean lockWrite() {
    WriteLock writeLock = readWriteLock.writeLock();
    @SuppressWarnings("java:S2222") //读锁在后续的业务逻辑中释放
    boolean lockSuccess = writeLock.tryLock();
    if (lockSuccess) {
      log.info("{}写锁已上锁", lockName);
    }

    return lockSuccess;
  }

  /**
   * 解锁读锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:54
   */
  public void unlockRead() {
    if (readWriteLock.getReadHoldCount() > 0) {
      ReadLock readLock = readWriteLock.readLock();
      readLock.unlock();
      log.info("{}读锁已解锁", lockName);
    } else {
      log.debug("{}读锁没有上锁，无需释放锁", lockName);
    }
  }

  /**
   * 解锁写锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:55
   */
  public void unlockWrite() {
    if (readWriteLock.getWriteHoldCount() > 0) {
      WriteLock readLock = readWriteLock.writeLock();
      readLock.unlock();
      log.info("{}写锁已解锁", lockName);
    } else {
      log.debug("{}写锁没有上锁，无需释放锁", lockName);
    }
  }

}