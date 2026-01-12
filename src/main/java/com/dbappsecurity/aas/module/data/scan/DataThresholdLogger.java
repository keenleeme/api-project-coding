package com.dbappsecurity.aas.module.data.scan;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import com.dbappsecurity.aas.module.data.entity.DataCleanupConfig;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据阈值日志记录对象，用于输出数据阈值判断时的过程信息，便于将来排查问题。
 *
 * 很重要，将来现场一旦对数据清理不理解，只能靠此日志来检查。
 *
 * @author spike.wang
 * @ClassName DataThresholdLogger.java
 * @createTime 2022/7/28 16:41:00
 */
@Slf4j
@Data
public class DataThresholdLogger {

  /**
   * data分区总大小
   */
  private long dataDiskTotalSize;

  /**
   * data分区可用大小
   */
  private long dataDiskUsableSize;

  /**
   * 数据清理配置信息
   */
  private DataCleanupConfig cleanupConfig;

  /**
   * 在线数据总大小上限
   */
  private long onlineSizeLimit;

  /**
   * 备份数据总大小上限
   */
  private long backupSizeLimit;

  /**
   * 当前在线数据总大小
   */
  private long onlineTotalSize;

  /**
   * 当前备份数据总大小
   */
  private long backupTotalSize;

  /**
   * 在线和还原数据分区列表
   */
  private List<DataPartition> onlineAndRestorePartitions;

  /**
   * 备份数据分区列表
   */
  private List<DataPartition> backupPartitions;

  /**
   * 因大小超过上限而被清理的在线数据列表（可能包含还原数据）
   */
  private List<DataPartition> onlineExceedLimit;

  /**
   * 因大小超过上限而被清理的备份数据列表
   */
  private List<DataPartition> backupExceedLimit;

  /**
   * 因保存天数超过上限而被清理的在线数据列表（可能包含还原数据）
   */
  private List<DataPartition> expirePartitionList;


  /**
   * 输出日志。样例：
   * <pre>
   *   磁盘数据扫描结果：磁盘上有1天在线数据，1天还原数据（还原数据的清理优先级低于在线数据）。磁盘上的备份数据有4天。
   *   /data总空间：193.97 GB，/data可用空间：183.05 GB。
   *   用户配置的在线数据空间最大使用百分比：85%，计算得出在线和还原数据使用上限为：164.88 GB，当前在线和还原数据已用空间之和为：5.84 MB。
   *   在线数据大小没有超过上限，无需清理。
   *   用户配置的日志留存天数为4天，当前没有超过上限，无需清理。
   *   用户配置的备份数据空间最大使用百分比：10%，计算得出备份数据使用上限为：19.4 GB，当前备份数据已用空间：1.04 MB。
   *   备份数据大小没有超过上限，无需清理。
   *   总结：在线数据无需清理，备份数据无需清理。
   * </pre>
   *
   * @author spike.wang
   * @date 2022/8/8 17:02
   */
  public void printLog() {
    if (!log.isInfoEnabled()) {
      return;
    }

    List<Object> logParams = new ArrayList<>();
    StringBuilder logBuilder = new StringBuilder("磁盘数据扫描结果：");
    logBuilder.append("磁盘上有{}天在线数据，{}天还原数据（还原数据的清理优先级低于在线数据）。");
    long onlinePartitionCount = this.onlineAndRestorePartitions.stream()
        .filter(dataPartition -> dataPartition.getOnlineDataStatus() == OnlineDataStatusEnum.ONLINE)
        .count();
    logParams.add(onlinePartitionCount);
    long restorePartitionCount = this.onlineAndRestorePartitions.stream()
        .filter(dataPartition -> dataPartition.getOnlineDataStatus() == OnlineDataStatusEnum.RESTORED)
        .count();
    logParams.add(restorePartitionCount);

    logBuilder.append("磁盘上的备份数据有{}天。");
    logParams.add(this.backupPartitions.size());

    logBuilder.append("/data总空间：{}，/data可用空间：{}。");
    logParams.add(FileUtil.readableFileSize(this.dataDiskTotalSize));
    logParams.add(FileUtil.readableFileSize(this.dataDiskUsableSize));

    logBuilder.append("用户配置的在线数据空间最大使用百分比：{}%，计算得出在线和还原数据使用上限为：{}，当前在线和还原数据已用空间之和为：{}。");
    logParams.add(this.cleanupConfig.getOnlineMaxPercent());
    logParams.add(FileUtil.readableFileSize(this.onlineSizeLimit));
    logParams.add(FileUtil.readableFileSize(this.onlineTotalSize));

    if (CollUtil.isNotEmpty(this.onlineExceedLimit)) {
      logBuilder.append("在线数据大小已超过上限，准备清理的日期列表为：{}，清理完成后剩余的在线和还原天数为{}天");
      logParams.add(this.getPartitionDate(this.onlineExceedLimit));
      logParams.add(this.onlineAndRestorePartitions.size() - this.onlineExceedLimit.size());
    } else {
      logBuilder.append("在线数据大小没有超过上限，无需清理。");
    }

    logBuilder.append("用户配置的日志留存天数为{}天，");
    logParams.add(this.cleanupConfig.getOnlineMaxDays());

    if (CollUtil.isNotEmpty(this.expirePartitionList)) {
      logBuilder.append("已超限，");
      if (CollUtil.isNotEmpty(this.onlineExceedLimit)) {
        logBuilder.append("需继续清理{}的在线数据。");
      } else {
        logBuilder.append("将清理{}的在线数据。");
      }
      logParams.add(this.getPartitionDate(this.expirePartitionList));
    } else {
      logBuilder.append("当前没有超过上限，无需清理。");
    }

    logBuilder.append("用户配置的备份数据空间最大使用百分比：{}%，计算得出备份数据使用上限为：{}，当前备份数据已用空间：{}。");
    logParams.add(this.cleanupConfig.getBackupMaxPercent());
    logParams.add(FileUtil.readableFileSize(this.backupSizeLimit));
    logParams.add(FileUtil.readableFileSize(this.backupTotalSize));

    if (CollUtil.isNotEmpty(backupExceedLimit)) {
      logBuilder.append("备份数据大小已超过上限，准备清理的备份日期列表为：{}。");
      logParams.add(this.getPartitionDate(this.backupExceedLimit));
    } else {
      logBuilder.append("备份数据大小没有超过上限，无需清理。");
    }

    logBuilder.append("总结：");
    Collection<DataPartition> onlineCleanList = CollUtil.union(this.onlineExceedLimit, this.expirePartitionList);
    if (CollUtil.isNotEmpty(onlineCleanList)) {
      logBuilder.append("将被删除的在线数据列表为：{}，");
      logParams.add(this.getPartitionDate(onlineCleanList));
    } else {
      logBuilder.append("在线数据无需清理，");
    }

    if (CollUtil.isNotEmpty(this.backupExceedLimit)) {
      logBuilder.append("将被删除的备份数据列表为：{}。");
      logParams.add(this.getPartitionDate(this.backupExceedLimit));
    } else {
      logBuilder.append("备份数据无需清理。");
    }

    Object[] logParamArray = logParams.toArray(new Object[0]);
    log.info(logBuilder.toString(), logParamArray);
  }


  private List<LocalDate> getPartitionDate(Collection<DataPartition> dataPartitions) {
    return dataPartitions.stream()
        .map(DataPartition::getDataPartitionDate)
        .collect(Collectors.toList());
  }

}
