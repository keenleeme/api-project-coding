package com.dbappsecurity.aas.module.data.entity;

import java.time.LocalDate;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据分区锁
 *
 * @author spike.wang
 * @ClassName DataPartitionLockBO.java
 * @createTime 2022/7/27 10:16:00
 */
@Slf4j
public class DataPartitionLockBO {

  /**
   * 分区日期
   */
  @Getter
  private final LocalDate partitionDate;

  /**
   * 在线数据读写锁
   */
  private final DataReadWriteLock onlineReadWriteLock;

  /**
   * 本地备份数据读写锁
   */
  private final DataReadWriteLock backupReadWriteLock;

  /**
   * 远程备份数据读写锁
   */
  private final DataReadWriteLock remoteReadWriteLock;


  public DataPartitionLockBO(LocalDate partitionDate) {
    this.partitionDate = partitionDate;
    String partitionDateString = partitionDate.toString();
    this.onlineReadWriteLock = new DataReadWriteLock("[" + partitionDateString + "]在线数据");
    this.backupReadWriteLock = new DataReadWriteLock("[" + partitionDateString + "]本地备份数据");
    this.remoteReadWriteLock = new DataReadWriteLock("[" + partitionDateString + "]远程备份数据");
  }

  /**
   * 锁定在线数据读锁
   *
   * @return boolean 在线数据读锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:45
   */
  public boolean lockOnlineRead() {
    return this.onlineReadWriteLock.lockRead();
  }

  /**
   * 解锁在线数据读锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:47
   */
  public void unlockOnlineRead() {
    this.onlineReadWriteLock.unlockRead();
  }

  /**
   * 锁定在线数据写锁
   *
   * @return boolean 在线数据写锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:47
   */
  public boolean lockOnlineWrite() {
    return this.onlineReadWriteLock.lockWrite();
  }

  /**
   * 解锁在线数据写锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:47
   */
  public void unlockOnlineWrite() {
    this.onlineReadWriteLock.unlockWrite();
  }

  /**
   * 锁定备份数据读锁
   *
   * @return boolean 备份数据读锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:48
   */
  public boolean lockBackupRead() {
    return this.backupReadWriteLock.lockRead();
  }

  /**
   * 解锁备份数据读锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:48
   */
  public void unlockBackupRead() {
    this.backupReadWriteLock.unlockRead();
  }

  /**
   * 锁定备份数据写锁
   *
   * @return boolean 备份数据写锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:48
   */
  public boolean lockBackupWrite() {
    return this.backupReadWriteLock.lockWrite();
  }

  /**
   * 解锁备份数据写锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:49
   */
  public void unlockBackupWrite() {
    this.backupReadWriteLock.unlockWrite();
  }

  /**
   * 锁定远程备份数据读锁
   *
   * @return boolean 远程备份数据读锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:49
   */
  public boolean lockRemoteRead() {
    return this.remoteReadWriteLock.lockRead();
  }

  /**
   * 解锁远程备份数据读锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:50
   */
  public void unlockRemoteRead() {
    this.remoteReadWriteLock.unlockRead();
  }

  /**
   * 锁定远程备份数据写锁
   *
   * @return boolean 远程备份数据写锁是否锁定成功
   *
   * @author spike.wang
   * @date 2022/8/8 14:50
   */
  public boolean lockRemoteWrite() {
    return this.remoteReadWriteLock.lockWrite();
  }

  /**
   * 解锁远程备份数据写锁
   *
   * @author spike.wang
   * @date 2022/8/8 14:51
   */
  public void unlockRemoteWrite() {
    this.remoteReadWriteLock.unlockWrite();
  }

}



