package com.dbappsecurity.aas.module.data.scan;

import cn.hutool.core.collection.CollUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.service.DataPartitionService;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 数据扫描定时任务主入口
 *
 * @author spike.wang
 * @ClassName DataScanMain.java
 * @createTime 2022/7/26 17:34:00
 */
@Slf4j
@Service
public class DataScanMain {


  private final OnlineDataScanService onlineDataScanService;

  private final BackupDataScanService backupDataScanService;

  private final DataPartitionService dataPartitionService;

  private final DataSizeThresholdService dataSizeThresholdService;

  private final DataSSDService dataSSDService;

  public DataScanMain(OnlineDataScanService onlineDataScanService, BackupDataScanService backupDataScanService,
      DataPartitionService dataPartitionService, DataSizeThresholdService dataSizeThresholdService,
      DataSSDService dataSSDService) {
    this.onlineDataScanService = onlineDataScanService;
    this.backupDataScanService = backupDataScanService;
    this.dataPartitionService = dataPartitionService;
    this.dataSizeThresholdService = dataSizeThresholdService;
    this.dataSSDService = dataSSDService;
  }

  /**
   * 主任务：扫描磁盘上的数据。扫描在线数据和备份数据，更新数据大小。如果发现某日期存在数据但数据库中不存在，则自动插入记录
   *
   * @author spike.wang
   * @date 2022/8/8 16:16
   */
  @Scheduled(fixedDelay = 10L, timeUnit = TimeUnit.MINUTES, initialDelay = 1L)
  public void scanData() {
    try {
      this.dataSSDService.checkAndMoveSSD();
    } catch (Exception e) {
      log.warn("检查固态磁盘存储任务异常，已忽略", e);
    }

    //在线数据的日期与数据大小的对应关系，如果某个日期在此集合中，则说明此天的数据在线
    Map<LocalDate, Long> dateOnlineSizeMapping;
    try {
      dateOnlineSizeMapping = this.onlineDataScanService.listOnlineDataSize();
    } catch (Exception e) {
      log.warn("无法枚举在线数据分区列表，跳过在线数据的刷新", e);
      dateOnlineSizeMapping = Collections.emptyMap();
    }

    //备份数据的日期与数据大小的对应关系，如果某个日期在此集合中，则说明此天的数据已备份
    Map<LocalDate, Long> dateBackupSizeMapping;
    try {
      dateBackupSizeMapping = this.backupDataScanService.listBackupDataSizeOnDisk();
    } catch (Exception e) {
      log.warn("无法枚举备份数据列表，跳过备份数据的刷新", e);
      dateBackupSizeMapping = Collections.emptyMap();
    }

    //在线数据的日期列表
    Set<LocalDate> onlineDateList = dateOnlineSizeMapping.keySet();
    //备份数据的日期列表
    Set<LocalDate> backupDateList = dateBackupSizeMapping.keySet();

    try {
      //磁盘上存在的所有数据的日期列表
      Set<LocalDate> allDateList = CollUtil.unionDistinct(onlineDateList, backupDateList);
      for (LocalDate partitionDate : allDateList) {
        Long onlineSize = dateOnlineSizeMapping.get(partitionDate);
        Long backupSize = dateBackupSizeMapping.get(partitionDate);
        //根据在线数据大小和备份数据大小，更新此日期的数据状态和大小信息
        DataPartition dataPartition = this.dataPartitionService.updateOrCreatePartitionSize(partitionDate, onlineSize,
            backupSize);
        log.debug("数据分区{}已更新数据大小", dataPartition.getDataPartitionDate());
      }
    } catch (Exception e) {
      log.warn("扫描更新数据分区信息时异常，本次扫描结果已丢弃", e);
    }

    //执行数据清理判断
    try {
      dataSizeThresholdService.checkAndDispatchCleanupTask();
    } catch (Exception e) {
      log.warn("进行数据清理判断时异常，本次判断跳过", e);
    }
  }


}
