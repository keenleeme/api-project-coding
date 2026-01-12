package com.dbappsecurity.aas.module.data.task.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.LocalBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * 数据还原服务
 *
 * @author spike.wang
 * @ClassName DataRestoreService.java
 * @createTime 2022/7/31 19:53:00
 */
@Slf4j
@Service
public class DataRestoreService implements IDataTaskExecuteService {

  /**
   * 任务参数名：在线状态。任务执行时，先把在线数据状态备份下来，一旦执行失败可以还原回去
   */
  protected static final String OLD_ONLINE_STATUS_PARAM = "oldOnlineStatus";

  /**
   * 任务参数名：备份文件路径。子类数据远程恢复可把下载下来的临时文件路径放入任务参数，此类取出文件路径进行恢复
   */
  protected static final String BAK_FILE_PATH_PARAM = "bakFilePath";

  private final DataLockService dataLockService;

  private final DataManageConfig dataManageConfig;

  private final DataManageMapper dataManageMapper;

  public DataRestoreService(DataLockService dataLockService, AppConfig appConfig, DataManageMapper dataManageMapper) {
    this.dataLockService = dataLockService;
    this.dataManageConfig = appConfig.getDataManage();
    this.dataManageMapper = dataManageMapper;
  }


  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.LOCAL_RESTORE;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    //任务类型为从本地还原，要求备份数据存在，且在线数据已清理
    if (dataPartition.getLocalBackupDataStatus() != LocalBackupDataStatusEnum.BACKED_UP) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "当前数据未备份，无法恢复");
    }
    if (dataPartition.getOnlineDataStatus() != OnlineDataStatusEnum.CLEARED) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "当前数据未清理，无法恢复");
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    //备份一下在线数据状态，然后把在线数据状态改为还原中，后面一旦执行失败，则根据备份过的在线数据状态还原回去
    DataPartition dataPartition = dataTask.getDataPartition();
    OnlineDataStatusEnum oldOnlineStatus = dataPartition.getOnlineDataStatus();
    dataTask.addTaskParam(OLD_ONLINE_STATUS_PARAM, oldOnlineStatus.name());

    dataPartition.setOnlineDataStatus(OnlineDataStatusEnum.RESTORING);

    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    return lock.lockBackupRead() && lock.lockOnlineWrite();
  }

  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();

    //备份文件路径，如果任务参数指定了备份文件路径就取任务参数中的路径，如果没有，就按照本地备份的路径格式去取
    Path bakFilePath = dataTask
        .getTaskParam(BAK_FILE_PATH_PARAM)
        .map(Objects::toString)
        .map(Path::of)
        .orElseGet(dataPartition::getBackupFilePath);

    if (!Files.exists(bakFilePath)) {
      throw this.failed("备份文件不存在");
    }

    if (!Files.isRegularFile(bakFilePath)) {
      throw this.failed("备份文件不是正确的文件");
    }

    dataTask.log("数据还原开始");

    //还原进程的错误流输出目录
    File backupErrorLogFile = new File(bakFilePath + ".log");

    List<Process> processes = null;
    try {
      processes = this.startDecompressProcess(backupErrorLogFile, dataPartition);
      Process lz4Process = processes.get(0);
      OutputStream outputStream = lz4Process.getOutputStream();
      this.decryptFile(bakFilePath, outputStream);
      dataTask.log("数据解密成功");
      for (Process process : processes) {
        boolean waitSuccess = process.waitFor(10L, TimeUnit.MINUTES);
        if (!waitSuccess) {
          log.warn("数据恢复解密时等待进程结束超时：{}", process);
        }
      }
      this.movePartitionToDetach(dataPartition);
    } catch (Exception e) {
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      String errorLogAll = FileUtil.readUtf8String(backupErrorLogFile);
      log.warn("数据解压命令执行失败，错误：{}", errorLogAll, e);
      dataTask.log("数据解压失败");
      throw this.failed("数据解压失败");
    } finally {
      if (processes != null) {
        for (Process process : processes) {
          process.destroy();
        }
      }
      FileUtils.deleteQuietly(backupErrorLogFile);
    }

    try {
      this.attachPartition(dataPartition.getLogPartitionName());
    } catch (Exception e) {
      log.warn("clickhouse日志分区attach失败", e);
      dataTask.log("数据分区恢复失败");
      throw this.failed("数据分区恢复失败");
    }

    dataTask.log("数据还原完成");
  }


  /**
   * 启动数据解压进程，进程从标准输入中读取，把文件解压到磁盘上
   *
   * @param backupErrorLogFile 进程错误日志输出文件
   * @param dataPartition      正在处理的数据分区
   *
   * @return java.util.List<java.lang.Process> 启动的数据解压进程，这些进程已经使用管道连接起来
   *
   * @author spike.wang
   * @date 2022/12/2 21:46
   */
  private List<Process> startDecompressProcess(File backupErrorLogFile, DataPartition dataPartition)
      throws IOException {
    Path clickHouseBackupPath = dataPartition.getClickHouseBackupPath();
    PathUtil.mkdir(clickHouseBackupPath);
    String[] lz4Cmd = new String[]{"lz4", "-d"};
    String[] tarCmd = new String[]{"tar", "-C", clickHouseBackupPath.toString(), "--strip-components=1", "--same-owner",
        "-xpf", "-"};

    //启动lz4解压和tar解包程序，把二者通过管道对接起来，这里把两个进程的错误都输出到同一个文件中，可能会出现日志内容相互影响甚至覆盖的情况，但概率很小，即使报错，大部分情况都是tar报错
    //这里也可以使用Java去实现解密、解压、解包的全流程，但需要多开一个线程，代码复杂，而且之前实测执行速度不如直接调命令，等将来做国产化时再考虑把这块改成Java实现
    ProcessBuilder lz4ProcessBuilder = new ProcessBuilder(lz4Cmd)
        .redirectError(backupErrorLogFile)
        .redirectOutput(Redirect.PIPE);
    ProcessBuilder tarProcessBuilder = new ProcessBuilder(tarCmd)
        .redirectInput(Redirect.PIPE)
        .redirectError(backupErrorLogFile)
        .redirectOutput(backupErrorLogFile);

    return ProcessBuilder.startPipeline(List.of(lz4ProcessBuilder, tarProcessBuilder));
  }

  /**
   * 解密备份文件，并把解密后的数据写入输出流
   *
   * @param encryptFilePath 备份文件Path
   * @param outputStream    解密后的数据写入到的输出流
   *
   * @author spike.wang
   * @date 2022/8/8 21:17
   */
  private void decryptFile(Path encryptFilePath, OutputStream outputStream) throws IOException {
    String backupSmKey = this.dataManageConfig.getBackupSmKey();
    byte[] keyBytes = Base64.getDecoder().decode(backupSmKey);
    SM4 sm4 = SmUtil.sm4(keyBytes);
    try (outputStream;
        InputStream inputStream = Files.newInputStream(encryptFilePath, StandardOpenOption.READ)) {
      sm4.decrypt(inputStream, outputStream, false);
    } catch (Exception e) {
      log.warn("数据备份文件{}解密失败", encryptFilePath, e);
      throw e;
    }
  }

  /**
   * 把解压出来的分区文件转移到对应数据目录的detached目录中，用于下一步的attach操作实现数据快速恢复
   *
   * @param dataPartition 当前正在处理的数据分区
   *
   * @author spike.wang
   * @date 2022/12/2 21:48
   */
  private void movePartitionToDetach(DataPartition dataPartition) throws IOException {
    //此数据分区的clickhouse备份根目录，例：/data/clickhouse/shadow/log_backup_20221015/
    Path clickHouseBackupPath = dataPartition.getClickHouseBackupPath();

    log.info("开始迁移数据分区{}的还原文件到detached路径", dataPartition.getDataPartitionDate());
    Path auditBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_AUDIT);
    String auditStorePath = this.dataManageMapper.getAuditStorePath();
    this.moveToDetach(auditBackupPath, Path.of(auditStorePath));

    Path alarmBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_ALARM);
    String alarmStorePath = this.dataManageMapper.getAlarmStorePath();
    this.moveToDetach(alarmBackupPath, Path.of(alarmStorePath));

    Path fileBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_FILE);
    String fileStorePath = this.dataManageMapper.getFileStorePath();
    this.moveToDetach(fileBackupPath, Path.of(fileStorePath));

    Path reportActiveAssetBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_ASSET);
    String reportActiveAssetStorePath = this.dataManageMapper.getReportActiveAssetStorePath();
    this.moveToDetach(reportActiveAssetBackupPath,Path.of(reportActiveAssetStorePath));

    Path reportActiveRiskBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_ACTIVE_RISK);
    String reportActiveRiskStorePath = this.dataManageMapper.getReportActiveRiskStorePath();
    this.moveToDetach(reportActiveRiskBackupPath,Path.of(reportActiveRiskStorePath));

    Path reportDataTagValuesBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_DATA_TAG_VALUES);
    String reportDataTagValuesStorePath = this.dataManageMapper.getReportDataTagValuesStorePathStorePath();
    this.moveToDetach(reportDataTagValuesBackupPath,Path.of(reportDataTagValuesStorePath));

    Path reportReportFrontPageAccessFlowDirectionBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ACCESS_FLOW_DIRECTION);
    String reportReportFrontPageAccessFlowDirectionStorePath = this.dataManageMapper.getReportReportFrontPageAccessFlowDirectionStorePath();
    this.moveToDetach(reportReportFrontPageAccessFlowDirectionBackupPath,Path.of(reportReportFrontPageAccessFlowDirectionStorePath));

    Path reportReportFrontPageAlarmNumSipBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_FRONT_PAGE_ALARM_NUM_SIP);
    String reportReportFrontPageAlarmNumSipStorePath = this.dataManageMapper.getReportFrontPageAlarmNumSipStorePath();
    this.moveToDetach(reportReportFrontPageAlarmNumSipBackupPath,Path.of(reportReportFrontPageAlarmNumSipStorePath));

    Path reportRiskBehaviorAnalyzeBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE);
    String reportRiskBehaviorAnalyzeStorePath = this.dataManageMapper.getReportRiskBehaviorAnalyzeStorePath();
    this.moveToDetach(reportRiskBehaviorAnalyzeBackupPath,Path.of(reportRiskBehaviorAnalyzeStorePath));

    Path reportRiskBehaviorAnalyzeApiDistributionBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_RISK_BEHAVIOR_ANALYZE_API_DISTRIBUTION);
    String reportRiskBehaviorAnalyzeApiDistributionStorePath = this.dataManageMapper.getReportRiskBehaviorAnalyzeApiDistributionStorePath();
    this.moveToDetach(reportRiskBehaviorAnalyzeApiDistributionBackupPath,Path.of(reportRiskBehaviorAnalyzeApiDistributionStorePath));

    Path reportVisitNumTrendBackupPath = clickHouseBackupPath.resolve(DataPartition.CLICKHOUSE_BACKUP_DIR_REPORT_VISIT_NUM_TREND);
    String reportVisitNumTrendStorePath = this.dataManageMapper.getReportVisitNumTrendStorePath();
    this.moveToDetach(reportVisitNumTrendBackupPath,Path.of(reportVisitNumTrendStorePath));

    log.info("已完成迁移数据分区{}的还原文件到detached路径", dataPartition.getDataPartitionDate());
  }

  /**
   * 通用操作：移动文件到detached目录，并设置文件权限
   *
   * @param dataPath  移动之前的数据目录，例：例：/data/clickhouse/shadow/log_backup_20221015/audit
   * @param storePath 目标表的数据存储目录（没有定位到detached），例：/data/clickhouse/store/889/8897dd39-d260-44ee-a329-abe87b4302ab/
   *
   * @author spike.wang
   * @date 2022/12/2 21:51
   */
  private void moveToDetach(Path dataPath, Path storePath) throws IOException {
    if (!Files.isDirectory(dataPath)) {
      return;
    }

    //此表的detached目录，例：/data/clickhouse/store/889/8897dd39-d260-44ee-a329-abe87b4302ab/detached
    Path detachedPath = storePath.resolve(DataPartition.CLICKHOUSE_DETACHED_DIR_NAME);
    if (!Files.isDirectory(detachedPath)) {
      //路径不是目录，有两种可能：路径不存在、路径是普通文件
      //这种情况下一般不可能发生，detached目录一般都会存在
      Files.deleteIfExists(detachedPath);
      Files.createDirectories(detachedPath);
    }
    //把数据目录下的所有文件移动到detached目录
    PathUtil.moveContent(dataPath, detachedPath, true);
    //开始给detached目录下的所有文件设置权限。clickhouse进程跑在clickhouse用户下，不授权可能读取不了
    //读取detached目录的父级目录的权限，并把此权限设置都复制到detached及子目录中
    PosixFileAttributes posixFileAttributes = Files.readAttributes(detachedPath.getParent(), PosixFileAttributes.class);
    log.info("数据恢复正在给目录{}设置文件权限", detachedPath);
    Files.walkFileTree(detachedPath, new SimpleFileVisitor<>() {
      @Override
      public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
        copyPathPosixAttributes(posixFileAttributes, dir);
        return super.preVisitDirectory(dir, attrs);
      }

      @Override
      public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        copyPathPosixAttributes(posixFileAttributes, file);
        return super.visitFile(file, attrs);
      }
    });
    log.info("数据恢复已完成目录{}的权限设置", detachedPath);
  }

  /**
   * 把权限赋给文件或目录
   *
   * @param posixFileAttributes 权限模板
   * @param pathToCopy          待赋权的路径
   *
   * @author spike.wang
   * @date 2022/12/2 22:08
   */
  private void copyPathPosixAttributes(PosixFileAttributes posixFileAttributes, Path pathToCopy) {
    try {
      PosixFileAttributeView fileAttributeView = Files.getFileAttributeView(pathToCopy,
          PosixFileAttributeView.class);
      fileAttributeView.setOwner(posixFileAttributes.owner());
      fileAttributeView.setGroup(posixFileAttributes.group());
      fileAttributeView.setPermissions(posixFileAttributes.permissions());
    } catch (Exception e) {
      log.warn("数据恢复时设置文件权限失败，可能导致文件无法被clickhouse读取，已忽略", e);
    }
  }

  /**
   * attach数据分区，完成数据恢复
   *
   * @param partitionName clickhouse数据分区名称
   *
   * @author spike.wang
   * @date 2022/12/2 22:09
   */
  private void attachPartition(String partitionName) {
    log.info("正在attach数据分区{}", partitionName);
    //clickhouse的attach操作，即使分区不存在，也不会报错
    this.dataManageMapper.attachAuditLogPartition(partitionName);
    this.dataManageMapper.attachAlarmLogPartition(partitionName);
    this.dataManageMapper.attachFileLogPartition(partitionName);
    this.dataManageMapper.attachReportActiveAssetPartition(partitionName);
    this.dataManageMapper.attachReportActiveRiskPartition(partitionName);
    this.dataManageMapper.attachReportDataTagValuesPartition(partitionName);
    this.dataManageMapper.attachReportFrontPageAccessFlowPartition(partitionName);
    this.dataManageMapper.attachReportFrontPageAlarmNumSipPartition(partitionName);
    this.dataManageMapper.attachReportRiskBehaviorAnalyzePartition(partitionName);
    this.dataManageMapper.attachReportRiskBehaviorAnalyzeApiDistributionPartition(partitionName);
    this.dataManageMapper.attachReportVisitNumTrendPartition(partitionName);
    log.info("已完成数据分区{}的attach操作", partitionName);
  }

  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    lock.unlockOnlineWrite();
    lock.unlockBackupRead();
  }

  @Override
  public void onSuccess(DataTask dataTask) {
    dataTask.getDataPartition().setOnlineDataStatus(OnlineDataStatusEnum.RESTORED);
  }

  @Override
  public void onFailed(DataTask dataTask) {
    //还原失败，拿之前备份过的在线数据状态去覆盖掉数据分区当前的在线数据状态，实现状态还原
    dataTask.getTaskParam(OLD_ONLINE_STATUS_PARAM)
        .map(Objects::toString)
        .map(s -> Enum.valueOf(OnlineDataStatusEnum.class, s))
        .ifPresent(status -> dataTask.getDataPartition().setOnlineDataStatus(status));
  }
}
