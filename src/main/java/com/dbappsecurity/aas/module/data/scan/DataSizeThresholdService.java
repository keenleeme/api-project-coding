package com.dbappsecurity.aas.module.data.scan;

import com.dbappsecurity.aas.module.data.entity.DataCleanupConfig;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import com.dbappsecurity.aas.module.data.service.DataPartitionService;
import com.dbappsecurity.aas.module.data.service.DataTaskService;
import java.io.File;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据分区阈值检查服务
 *
 * @author spike.wang
 * @ClassName DataSizeThresholdService.java
 * @createTime 2022/7/28 14:41:00
 */
@Slf4j
@Service
public class DataSizeThresholdService {

  /**
   * 数据分区基础目录
   */
  @SuppressWarnings("java:S1075") //只考虑Linux下的文件路径
  private static final String DATA_BASE_PATH = "/data";


  private final DataPartitionService dataPartitionService;


  private final DataConfigService dataConfigService;


  private final DataTaskService dataTaskService;


  public DataSizeThresholdService(DataPartitionService dataPartitionService, DataConfigService dataConfigService,
      DataTaskService dataTaskService) {
    this.dataPartitionService = dataPartitionService;
    this.dataConfigService = dataConfigService;
    this.dataTaskService = dataTaskService;
  }

  /**
   * 检查数据大小并分发数据清理任务
   *
   * @author spike.wang
   * @date 2022/8/8 16:23
   */
  public void checkAndDispatchCleanupTask() {
    //构建Logger，用于记录数据清理判断的整个过程，当现场的数据清理出现问题时，此日志几乎可以认为是唯一的记录黑匣子，各种判断都来自于此
    DataThresholdLogger logger = new DataThresholdLogger();

    //data分区的总大小
    long dataDiskTotalSize = this.getDataDiskTotalSize();
    logger.setDataDiskTotalSize(dataDiskTotalSize);

    //data分区的可用大小
    long dataDiskUsableSize = this.getDataDiskUsableSize();
    logger.setDataDiskUsableSize(dataDiskUsableSize);

    //数据清理的配置
    DataCleanupConfig cleanupConfig = this.dataConfigService.getCleanupConfig();
    logger.setCleanupConfig(cleanupConfig);

    //根据数据清理的配置，结合data分区总大小，计算出在线数据最大使用百分比
    long onlineSizeLimit = dataDiskTotalSize * cleanupConfig.getOnlineMaxPercent() / 100L;
    logger.setOnlineSizeLimit(onlineSizeLimit);

    //根据数据清理的配置，结合data分区总大小，计算出备份数据最大使用百分比
    long backupSizeLimit = dataDiskTotalSize * cleanupConfig.getBackupMaxPercent() / 100L;
    logger.setBackupSizeLimit(backupSizeLimit);

    //列出所有的在线和还原的数据分区，这些数据会用来判断数据是否需要清理
    List<DataPartition> onlineAndRestorePartitions = this.dataPartitionService.listOnlineAndRestorePartitions();
    //在线和还原数据分区排序：在线数据在前，还原数据在后。相同数据状态中，按照日期排序，旧日期在先，新日期在后。
    //实现的效果：清理时从最早的开始清理，如果把在线数据清理完了，数据依然超过上限，就开始清理还原数据，还原数据也按日期从早到晚开始清理
    //如果不把还原数据放在最后，那么由于还原数据一般都是很老的日期，所以每次清理时肯定先清理还原数据，导致还原数据一还原就被清理，达不到还原的效果，
    //所以还原数据的优先级放在在线数据的后面。完全不清理还原数据也不行，因为万一还原了某个特别大的数据，此天的数据如果一直不清理，设备可能再也无法入库新的数据
    //所以还原数据也会清，只不过在线数据清完之后才轮得到还原数据。一般情况下，还原数据是不会触发自动清理，都是手动清理
    onlineAndRestorePartitions.sort(
        Comparator.<DataPartition>comparingInt(p -> p.getOnlineDataStatus() == OnlineDataStatusEnum.ONLINE ? 0 : 1)
            .thenComparing(DataPartition::compareTo));
    logger.setOnlineAndRestorePartitions(onlineAndRestorePartitions);

    //列出所有的备份数据分区列表，从早到晚开始排列
    List<DataPartition> backupPartitions = this.dataPartitionService.listBackupPartitions();
    Collections.sort(backupPartitions);
    logger.setBackupPartitions(backupPartitions);

    //在线数据总大小
    long onlineTotalSize = onlineAndRestorePartitions.stream()
        .mapToLong(DataPartition::getOnlineDataSize)
        .sum();
    logger.setOnlineTotalSize(onlineTotalSize);

    //备份数据总大小
    long backupTotalSize = backupPartitions.stream()
        .mapToLong(DataPartition::getBackupDataSize)
        .sum();
    logger.setBackupTotalSize(backupTotalSize);

    //数据清理判断开始
    //在线数据因为大小超过上限而被删除的数据列表
    List<DataPartition> onlineExceedLimit;
    //在线数据应该删除的数据大小，至少应删除这些大小的数据才能把在线数据降到阈值以下
    long onlineDeleteSize = onlineTotalSize - onlineSizeLimit;
    if (onlineSizeLimit > 0 && onlineDeleteSize > 0) {
      log.debug("在线数据需要至少清理大小{}才能把使用率降到用户配置的上限", onlineDeleteSize);
      //根据删除大小，计算应该删除哪些分区，才能删够这些大小
      onlineExceedLimit = this.listDeletePartitionsBySize(onlineAndRestorePartitions, onlineDeleteSize,
          DataPartition::getOnlineDataSize);
    } else {
      //在线数据大小没有超过上限
      onlineExceedLimit = Collections.emptyList();
    }
    logger.setOnlineExceedLimit(onlineExceedLimit);

    //备份数据因为大小超过上限而被删除的数据列表
    List<DataPartition> backupExceedLimit;
    //备份数据应该删除的数据大小，至少应删除这些大小的数据才能把备份数据降到阈值以下
    long backupDeleteSize = backupTotalSize - backupSizeLimit;
    if (backupSizeLimit > 0 && backupDeleteSize > 0) {
      log.debug("备份数据需要至少清理大小{}才能把使用率降到用户配置的上限", backupDeleteSize);
      //根据删除大小，计算应该删除哪些分区，才能删够这些大小
      backupExceedLimit = this.listDeletePartitionsBySize(backupPartitions, backupDeleteSize,
          DataPartition::getBackupDataSize);
    } else {
      //备份数据大小没有超过上限
      backupExceedLimit = Collections.emptyList();
    }
    logger.setBackupExceedLimit(backupExceedLimit);

    //在线数据因为超过保存天数而被删除的数据列表
    List<DataPartition> expirePartitionList;
    //在线数据超了多少天 = 在线和还原数据天数 - 在线数据因大小超过上限而被清理的天数 - 在线数据保留天数配置
    int expireDays = onlineAndRestorePartitions.size() - onlineExceedLimit.size() - cleanupConfig.getOnlineMaxDays();
    if (expireDays > 0) {
      log.debug("在线数据最大保存{}天，还需要再清理{}天的数据才能满足日志留存天数", cleanupConfig.getOnlineMaxDays(), expireDays);
      //根据要删除的天数，取在线和还原数据列表的子集
      int skipCount = onlineExceedLimit.size();
      expirePartitionList = onlineAndRestorePartitions.subList(skipCount, (skipCount + expireDays));
    } else {
      //在线数据没有超过保存天数，或者在线数据在删除了超过大小上限之后已经没有超过保存天数了
      expirePartitionList = Collections.emptyList();
    }
    logger.setExpirePartitionList(expirePartitionList);

    //各种清理判断已经处理完毕，得到了判断结果，此时输出日志，供事后排查
    logger.printLog();

    if (cleanupConfig.getEnable() != 1) {
      log.info("数据自动清理未启用，不执行清理动作");
      return;
    }
    //派发数据清理任务
    for (DataPartition dataPartition : onlineExceedLimit) {
      this.dataTaskService.createAutoTask(dataPartition, DataTaskTypeEnum.ONLINE_CLEANUP, "在线数据空间达到上限，触发清理");
    }
    for (DataPartition dataPartition : expirePartitionList) {
      this.dataTaskService.createAutoTask(dataPartition, DataTaskTypeEnum.ONLINE_CLEANUP, "在线数据保存天数达到上限，触发清理");
    }
    for (DataPartition dataPartition : backupExceedLimit) {
      this.dataTaskService.createAutoTask(dataPartition, DataTaskTypeEnum.BACKUP_CLEANUP, "备份数据空间达到上限，触发清理");
    }
    //数据清理结束
  }

  /**
   * 获取data分区总大小，如果存在data分区则取data分区，不存在则取根分区
   *
   * @return long data分区总大小
   *
   * @author spike.wang
   * @date 2022/8/8 16:45
   */
  private long getDataDiskTotalSize() {
    long dataDiskTotalSize;
    try {
      FileStore fileStore = Files.getFileStore(Path.of(DATA_BASE_PATH));
      dataDiskTotalSize = fileStore.getTotalSpace();
    } catch (Exception e) {
      log.warn("无法获取{}的FileStore，使用传统方式计算分区容量", DATA_BASE_PATH, e);
      File file = new File(DATA_BASE_PATH);
      dataDiskTotalSize = file.getTotalSpace();
    }

    return dataDiskTotalSize;
  }

  /**
   * 获取data分区可用大小，用于输出日志，如果存在data分区则取data分区，不存在则取根分区
   *
   * @return long data分区可用大小
   *
   * @author spike.wang
   * @date 2022/8/8 16:49
   */
  private long getDataDiskUsableSize() {
    long dataDiskUsableSpace;
    try {
      FileStore fileStore = Files.getFileStore(Path.of(DATA_BASE_PATH));
      dataDiskUsableSpace = fileStore.getUsableSpace();
    } catch (Exception e) {
      log.warn("无法获取{}的FileStore，使用传统方式计算分区可用容量", DATA_BASE_PATH, e);
      File file = new File(DATA_BASE_PATH);
      dataDiskUsableSpace = file.getUsableSpace();
    }

    return dataDiskUsableSpace;
  }

  /**
   * 根据应该删除的数据大小，截取应该删除的数据分区列表
   *
   * @param dataPartitions 原始数据分区列表
   * @param deleteSize     应该删除的大小
   * @param sizeGetter     数据分区转为大小的转换逻辑
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataPartition> 根据应删除的数据大小截取的应删除的数据分区列表
   *
   * @author spike.wang
   * @date 2022/8/8 16:57
   */
  private List<DataPartition> listDeletePartitionsBySize(List<DataPartition> dataPartitions, long deleteSize,
      ToLongFunction<DataPartition> sizeGetter) {
    AtomicLong scannedSize = new AtomicLong(0L);

    return dataPartitions.stream()
        .takeWhile(dataPartition -> scannedSize.getAndAdd(sizeGetter.applyAsLong(dataPartition)) < deleteSize)
        .collect(Collectors.toList());
  }


}
