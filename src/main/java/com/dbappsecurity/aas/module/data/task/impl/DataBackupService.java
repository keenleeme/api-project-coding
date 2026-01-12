package com.dbappsecurity.aas.module.data.task.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.LocalBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * 数据备份执行服务
 *
 * @author spike.wang
 * @ClassName DataBackupService.java
 * @createTime 2022/7/29 9:53:00
 */
@Slf4j
@Service
public class DataBackupService implements IDataTaskExecuteService {

  /**
   * 旧的备份状态的参数名。在修改数据分区的备份状态之前，先把旧状态当做任务参数存放在任务信息中，如果执行失败，则取出此参数，还原之前的状态枚举
   */
  private static final String OLD_LOCAL_BACKUP_STATUS_PARAM = "oldBackupStatus";


  private final DataLockService dataLockService;

  private final DataManageMapper dataManageMapper;

  private final DataConfigService dataConfigService;

  private final DataManageConfig dataManageConfig;

  public DataBackupService(DataLockService dataLockService, DataManageMapper dataManageMapper,
      DataConfigService dataConfigService, AppConfig appConfig) {
    this.dataLockService = dataLockService;
    this.dataManageMapper = dataManageMapper;
    this.dataConfigService = dataConfigService;
    this.dataManageConfig = appConfig.getDataManage();
  }


  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.BACKUP;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    OnlineDataStatusEnum onlineDataStatus = dataPartition.getOnlineDataStatus();
    if (onlineDataStatus != OnlineDataStatusEnum.ONLINE && onlineDataStatus != OnlineDataStatusEnum.RESTORED) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED,
          (Object) "当前数据未在线，无法备份在线数据");
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();
    LocalBackupDataStatusEnum oldBackupStatus = dataPartition.getLocalBackupDataStatus();
    //备份一下数据分区的备份数据状态，放入任务参数中，将来万一执行失败，可还原
    dataTask.addTaskParam(OLD_LOCAL_BACKUP_STATUS_PARAM, oldBackupStatus.name());
    //数据状态：备份中
    dataPartition.setLocalBackupDataStatus(LocalBackupDataStatusEnum.BACKING_UP)
        .setBackupDataSize(0L);

    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    return lock.lockOnlineRead() && lock.lockBackupWrite();
  }

  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();
    try {
      Files.createDirectories(dataPartition.getBackupDir());
    } catch (Exception e) {
      log.warn("备份数据时创建备份目录失败", e);
      dataTask.log("备份数据目录创建失败");
      throw this.failed("备份数据目录创建失败");
    }
    dataTask.log("备份数据目录已创建");

    dataTask.log("数据备份开始");

    String logPartitionName = dataPartition.getLogPartitionName();
    Path clickhouseBackupPath = dataPartition.getClickHouseBackupPath();

    try {
      //删除可能已存在的备份，处理可能上次备份失败的情况
      this.removeClickHouseBackup(logPartitionName, clickhouseBackupPath);
      //生成新的备份，此备份依赖磁盘的硬链接实现，如果此分区当前并不繁忙，则是瞬间生成
      this.generateClickHouseBackup(logPartitionName, clickhouseBackupPath);
      dataTask.log("数据快照创建完成");
    } catch (Exception e) {
      log.warn("clickhouse备份时数据快照创建失败", e);
      dataTask.log("数据快照创建失败");
      throw this.failed("数据快照创建失败");
    }

    //备份文件的文件路径
    Path backupFilePath = dataPartition.getBackupFilePath();
    File backupErrorLogFile = new File(backupFilePath + ".log");

    dataTask.log("正在压缩并加密数据");
    List<Process> processes = null;
    try {
      //启动进程组，组中的各个进程通过管道串联起来，最后一个进程把备份结果放入进程的标准输出流，把进程的输出流进行加密，写盘，即可完成备份
      processes = this.startCompressProcess(clickhouseBackupPath, backupErrorLogFile);
      Process lz4Process = CollUtil.getLast(processes);
      //进程的标准输出流对应JVM视角的inputStream
      InputStream inputStream = lz4Process.getInputStream();
      this.encryptBackupFile(inputStream, backupFilePath);
      for (Process process : processes) {
        process.waitFor();
      }
    } catch (Exception e) {
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      String errorLogAll = FileUtil.readUtf8String(backupErrorLogFile);
      log.warn("数据备份过程中压缩命令执行失败，错误：{}", errorLogAll, e);
      dataTask.log("数据备份操作失败");
      throw this.failed("数据备份操作失败");
    } finally {
      if (processes != null) {
        for (Process process : processes) {
          process.destroy();
        }
      }
      try {
        this.removeClickHouseBackup(logPartitionName, clickhouseBackupPath);
      } catch (Exception e) {
        log.warn("移除clickhouse备份数据时失败，已忽略", e);
      }
      FileUtils.deleteQuietly(backupErrorLogFile);
    }

    //获取备份文件大小并更新进数据分区对象
    long backupSize = FileUtil.size(backupFilePath.toFile());
    dataPartition.setBackupDataSize(backupSize);

    dataTask.log("数据备份完成");
  }

  /**
   * 生成clickhouse数据备份。使用clickhouse的freeze功能，创建数据的硬链接，可实现快速备份。如果要备份的目录不在/data/clickhouse中，则会创建软链
   *
   * @param partitionName        分区名称
   * @param clickhouseBackupPath clickhouse数据备份生成目录
   *
   * @author spike.wang
   * @date 2022/12/2 20:31
   */
  private void generateClickHouseBackup(String partitionName, Path clickhouseBackupPath) throws IOException {
    //clickhouse数据备份生成目录的名称
    String backupDirName = clickhouseBackupPath.getFileName().toString();

    log.info("开始生成clickhouse数据分区{}硬链接", partitionName);
    //如果备份失败，则大部分情况下在此处就会报错
    this.dataManageMapper.freezeAuditPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeAlarmPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeFilePartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportActiveAssetPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportActiveRiskPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportDataTagValuesPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportFrontPageAccessFlowPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportFrontPageAlarmNumSipPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportRiskBehaviorAnalyzePartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportRiskBehaviorAnalyzeApiDistributionPartition(partitionName, backupDirName);
    this.dataManageMapper.freezeReportVisitNumTrendPartition(partitionName, backupDirName);
    log.info("clickhouse数据分区{}硬链接已生成", partitionName);

    //迁移备份数据文件，把带有UUID的路径全部提取成固定路径，解决跨设备数据迁移或者设备重装之后的数据恢复问题
    log.info("开始迁移clickhouse数据分区{}硬链接文件", partitionName);
    //迁移审计日志的备份数据文件
    List<String> auditShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_AUDIT, partitionName,
        backupDirName);
    Path auditMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_AUDIT);
    this.moveShadowPath(auditShadowPathList, auditMovePath);

    //迁移告警日志的备份数据文件
    List<String> alarmShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_ALARM, partitionName,
        backupDirName);
    Path alarmMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_ALARM);
    this.moveShadowPath(alarmShadowPathList, alarmMovePath);

    //迁移文件日志的备份数据文件
    List<String> fileShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_FILE, partitionName,
        backupDirName);
    Path fileMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_FILE);
    this.moveShadowPath(fileShadowPathList, fileMovePath);

    //迁移report_active_asset日志的备份数据文件
    List<String> reportActiveAssetShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_ACTIVE_ASSET, partitionName,
        backupDirName);
    Path reportActiveAssetMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_ASSET);
    this.moveShadowPath(reportActiveAssetShadowPathList, reportActiveAssetMovePath);

    //迁移report_active_risk日志的备份数据文件
    List<String> reportActiveRiskShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_ACTIVE_RISK, partitionName,
        backupDirName);
    Path reportActiveRiskMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_RISK);
    this.moveShadowPath(reportActiveRiskShadowPathList, reportActiveRiskMovePath);

    //迁移report_data_tag_values日志的备份数据文件
    List<String> reportDataTagValuesShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_DATA_TAG_VALUES, partitionName,
        backupDirName);
    Path reportDataTagValuesMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_DATA_TAG_VALUES);
    this.moveShadowPath(reportDataTagValuesShadowPathList, reportDataTagValuesMovePath);

    //迁移report_front_page_access_flow_direction日志的备份数据文件
    List<String> reportFrontPageAccessFlowDirectionShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_FRONT_PAGE_ACCESS_FLOW_DIRECTION, partitionName,
        backupDirName);
    Path reportFrontPageAccessFlowMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ACCESS_FLOW_DIRECTION);
    this.moveShadowPath(reportFrontPageAccessFlowDirectionShadowPathList, reportFrontPageAccessFlowMovePath);

    //迁移report_front_page_alarm_num_sip日志的备份数据文件
    List<String> reportFrontPageAlarmNumSipShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_FRONT_PAGE_ALARM_NUM_SIP, partitionName,
        backupDirName);
    Path reportFrontPageAlarmNumSipMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ALARM_NUM_SIP);
    this.moveShadowPath(reportFrontPageAlarmNumSipShadowPathList, reportFrontPageAlarmNumSipMovePath);

    //迁移report_risk_behavior_analyze日志的备份数据文件
    List<String> reportRiskBehaviorAnalyzeShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_RISK_BEHAVIOR_ANALYZE, partitionName,
        backupDirName);
    Path reportRiskBehaviorAnalyzeMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE);
    this.moveShadowPath(reportRiskBehaviorAnalyzeShadowPathList, reportRiskBehaviorAnalyzeMovePath);

    //迁移report_risk_behavior_analyze_api_distribution日志的备份数据文件
    List<String> reportRiskBehaviorAnalyzeApiDistributionShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_RISK_BEHAVIOR_ANALYZE_API_DISTRIBUTION, partitionName,
        backupDirName);
    Path reportRiskBehaviorAnalyzeApiDistributionMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE_API_DISTRIBUTION);
    this.moveShadowPath(reportRiskBehaviorAnalyzeApiDistributionShadowPathList, reportRiskBehaviorAnalyzeApiDistributionMovePath);

    //迁移report_visit_num_trend日志的备份数据文件
    List<String> reportVisitNumTrendShadowPathList = this.dataManageMapper.getPartitionShadowPaths(
        DataPartition.CLICKHOUSE_TABLE_NAME_REPORT_VISIT_NUM_TREND, partitionName,
        backupDirName);
    Path reportVisitNumTrendMovePath = clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_VISIT_NUM_TREND);
    this.moveShadowPath(reportVisitNumTrendShadowPathList, reportVisitNumTrendMovePath);

    log.info("clickhouse数据分区{}硬链接文件迁移完毕", partitionName);

    PathUtil.del(clickhouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_STORE));
  }

  /**
   * 迁移clickhouse数据备份产生的shadow目录文件，把带有UUID路径的数据文件提取成固定路径，解决重装或跨设备迁移问题
   * 根据源路径和目标路径是否在同一分区，选择移动文件或创建软链接
   *
   * @param shadowPathList       part的shadow路径列表，如：[/data-ssd/clickhouse/shadow/log_audit_20251022/store/179/179ab271-01ba-46f2-b42d-989f0a72a9d8/20251022_1886_1922_2/]
   * @param shadowMovePath       备份文件转移到的路径，例：/data/clickhouse/shadow/log_backup_20221015/audit
   *
   * @author spike.wang
   * @date 2022/12/2 21:28
   */
  private void moveShadowPath(List<String> shadowPathList, Path shadowMovePath) throws IOException {
    //可能存在上次的脏文件（一般不可能，因为任务开始执行时有清理）
    PathUtil.del(shadowMovePath);
    //创建目标目录，下一步mv的时候会把part目录mv到此目录中
    PathUtil.mkdir(shadowMovePath);
    log.info("正在把clickhouse的part路径{}迁移到{}中", shadowPathList, shadowMovePath);
    
    for (String shadowPath : shadowPathList) {
      Path sourcePath = Path.of(shadowPath).toAbsolutePath();
      // 判断源路径和目标路径是否在同一个文件系统/分区中
      boolean sameFileStore = Files.getFileStore(sourcePath).equals(Files.getFileStore(shadowMovePath));
      
      if (sameFileStore) {
        // 同一分区，使用移动操作
        log.debug("源路径{}和目标路径{}在同一分区，使用move操作", shadowPath, shadowMovePath);
        PathUtil.move(sourcePath, shadowMovePath, true);
      } else {
        // 不同分区，创建软链接，使用绝对路径
        log.debug("源路径{}和目标路径{}在不同分区，创建软链接", shadowPath, shadowMovePath);
        Path targetPath = shadowMovePath.resolve(sourcePath.getFileName());
        Files.createSymbolicLink(targetPath, sourcePath);
      }
    }
    log.info("clickhouse的part路径{}迁移到{}结束", shadowPathList, shadowMovePath);
  }

  /**
   * 解除clickhouse自身对数据分区的备份状态，并清理备份过程中产生的文件
   *
   * @param partitionName        数据分区名称
   * @param clickhouseBackupPath clickhouse此数据分区的备份路径，例：/data/clickhouse/shadow/log_backup_20221015/
   *
   * @author spike.wang
   * @date 2022/12/2 21:36
   */
  private void removeClickHouseBackup(String partitionName, Path clickhouseBackupPath) {
    String backupDirName = clickhouseBackupPath.getFileName().toString();

    //unfreeze一般情况下不会报错，哪怕之前没有freeze也不会报错
    this.dataManageMapper.unfreezeAuditPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeAlarmPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeFilePartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportActiveAssetPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportActiveRiskPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportDataTagValuesPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportFrontPageAccessFlowPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportFrontPageAlarmNumSipPartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportRiskBehaviorAnalyzePartition(partitionName, backupDirName);
    this.dataManageMapper.unfreezeReportRiskBehaviorAnalyzeApiDistributionPartition(partitionName,backupDirName);
    this.dataManageMapper.unfreezeReportVisitNumTrendPartition(partitionName, backupDirName);

    //获取分区的所有磁盘路径，并删除每个磁盘上的shadow备份目录
    List<String> diskPaths = this.dataManageMapper.getPartitionDiskPaths(partitionName);
    if (CollUtil.isNotEmpty(diskPaths)) {
      for (String diskPath : diskPaths) {
        Path shadowBackupPath = Path.of(diskPath, "shadow", backupDirName);
        FileUtils.deleteQuietly(shadowBackupPath.toFile());
      }
    }

    //删除此日的数据备份基础目录，因为备份期间的工作目录在这里，如果此天的数据全在SSD上，则上一步不会有/data的路径，但/data的路径依然存在
    FileUtils.deleteQuietly(clickhouseBackupPath.toFile());
  }

  /**
   * 启动数据压缩进程
   *
   * 这里数据的打包和压缩借助系统的tar和lz4命令实现，其实这里也可以使用Java去实现，但需要多开一个线程，且lz4在流式压缩情况下设置等级较为麻烦。借助系统的命令比较简单明了
   *
   * @param clickhouseBackupPath 待压缩的clickhouse数据备份路径
   * @param backupErrorLogFile   压缩过程中的错误日志文件（一般情况下不会写入）
   *
   * @return java.util.List<java.lang.Process> 启动后的进程列表，这些进程已经使用管道连接起来了
   *
   * @author spike.wang
   * @date 2022/12/2 21:42
   */
  private List<Process> startCompressProcess(Path clickhouseBackupPath, File backupErrorLogFile) throws IOException {
    DataLocalBackupConfig dataLocalBackupConfig = this.dataConfigService.getDataLocalBackupConfig();
    //压缩等级，1 - 9之间
    Integer compressLevel = dataLocalBackupConfig.getDataLocalBackupCompressLevel();
    compressLevel = Math.min(compressLevel, 9);
    compressLevel = Math.max(compressLevel, 1);

    Path backupContextPath = clickhouseBackupPath.getParent();
    String[] tarCmd = new String[]{"tar", "-C", backupContextPath.toString(), "-h", "-cf", "-",
        clickhouseBackupPath.getFileName().toString()};
    String[] lz4Cmd = new String[]{"lz4", "-z", "-" + compressLevel};

    //启动tar打包和lz4压缩程序，把二者通过管道对接起来，这里把两个进程的错误都输出到同一个文件中，可能会出现日志内容相互影响甚至覆盖的情况，但概率很小，即使报错，大部分情况都是tar报错
    //这里也可以使用Java去实现打包、压缩、加密的全流程，但需要多开一个线程，代码复杂，而且之前实测执行速度不如直接调命令，等将来做国产化时再考虑把这块改成Java实现

    ProcessBuilder tarProcessBuilder = new ProcessBuilder(tarCmd)
        .redirectError(backupErrorLogFile)
        .redirectOutput(Redirect.PIPE);
    ProcessBuilder lz4ProcessBuilder = new ProcessBuilder(lz4Cmd)
        .redirectInput(Redirect.PIPE)
        .redirectError(backupErrorLogFile);

    return ProcessBuilder.startPipeline(List.of(tarProcessBuilder, lz4ProcessBuilder));
  }


  /**
   * 加密备份文件并写入磁盘
   *
   * @param inputStream    外界的备份内容输入流
   * @param backupFilePath 写入的磁盘文件路径
   *
   * @author spike.wang
   * @date 2022/8/8 20:51
   */
  private void encryptBackupFile(InputStream inputStream, Path backupFilePath) {
    String backupSmKey = this.dataManageConfig.getBackupSmKey();
    byte[] keyBytes = Base64.getDecoder().decode(backupSmKey);
    SM4 sm4 = SmUtil.sm4(keyBytes);
    FileUtils.deleteQuietly(backupFilePath.toFile());

    try (OutputStream outputStream = Files.newOutputStream(backupFilePath, StandardOpenOption.CREATE,
        StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
        inputStream) {
      sm4.encrypt(inputStream, outputStream, false);
      log.info("数据备份文件{}写入并加密完成", backupFilePath);
    } catch (Exception e) {
      log.warn("数据备份文件{}加密失败", backupFilePath, e);
      //加密失败，备份文件也无法使用，直接删除
      FileUtils.deleteQuietly(backupFilePath.toFile());
      throw this.failed("备份文件处理失败");
    }
  }


  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    lock.unlockOnlineRead();
    lock.unlockBackupWrite();
  }

  @Override
  public void onSuccess(DataTask dataTask) {
    dataTask.getDataPartition().setLocalBackupDataStatus(LocalBackupDataStatusEnum.BACKED_UP);
  }

  @Override
  public void onFailed(DataTask dataTask) {
    //数据备份失败，取出此分区原来的备份状态，重新填充进去，实现状态恢复
    Optional<Object> oldBackupStatus = dataTask.getTaskParam(OLD_LOCAL_BACKUP_STATUS_PARAM);
    oldBackupStatus.map(Objects::toString)
        .map(s -> Enum.valueOf(LocalBackupDataStatusEnum.class, s))
        .ifPresent(status -> dataTask.getDataPartition().setLocalBackupDataStatus(status));
  }


}
