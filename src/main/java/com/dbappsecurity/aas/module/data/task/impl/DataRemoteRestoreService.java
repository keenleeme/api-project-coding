package com.dbappsecurity.aas.module.data.task.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.ftp.FtpException;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.client.FileClientBuilder;
import com.dbappsecurity.aas.module.data.client.IFileClient;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.RemoteBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import java.nio.file.Path;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * 数据远程恢复服务
 *
 * @author spike.wang
 * @ClassName DataRemoteRestoreService.java
 * @createTime 2022/8/1 19:45:00
 */
@Slf4j
@Service
public class DataRemoteRestoreService extends DataRestoreService {

  private final DataLockService dataLockService;

  private final DataConfigService dataConfigService;

  private final AppConfig appConfig;

  public DataRemoteRestoreService(DataLockService dataLockService, DataConfigService dataConfigService,
      AppConfig appConfig, DataManageMapper dataManageMapper) {
    super(dataLockService, appConfig, dataManageMapper);
    this.dataLockService = dataLockService;
    this.dataConfigService = dataConfigService;
    this.appConfig = appConfig;
  }


  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.REMOTE_RESTORE;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    //任务类型为从远程还原，由于远程备份数据刷新未开发，无法准确判断远程是否存在数据，所以这里不对远程数据做严格判断，在线数据要求已清理，远程备份数据要求不是上传中
    if (dataPartition.getOnlineDataStatus() != OnlineDataStatusEnum.CLEARED) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "当前数据未清理，无法还原");
    }
    if (dataPartition.getRemoteBackupDataStatus() == RemoteBackupDataStatusEnum.UPLOADING) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED,
          (Object) "当前数据上传未完成，无法还原");
    }

    //任务类型为数据上传，要求备份配置为启用
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    Integer dataRemoteBackupEnable = dataRemoteBackupConfig.getDataRemoteBackupEnable();
    if (dataRemoteBackupEnable == null || dataRemoteBackupEnable != 1) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "备份服务器配置状态未启用，无法还原");
    }

    Path remotePath = this.buildRemotePath(dataPartition);
    try (IFileClient fileClient = FileClientBuilder.buildClient(dataRemoteBackupConfig)) {
      boolean remoteFileExists = fileClient.remoteFileExists(remotePath);
      if (!remoteFileExists) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "远端文件不存在，无法还原");
      }
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    //备份此分区的在线数据状态，然后再把在线数据状态改为恢复中。将来任务一旦执行失败，则根据备份过的状态进行还原
    DataPartition dataPartition = dataTask.getDataPartition();
    OnlineDataStatusEnum oldOnlineStatus = dataPartition.getOnlineDataStatus();
    dataTask.addTaskParam(OLD_ONLINE_STATUS_PARAM, oldOnlineStatus.name());

    dataPartition.setOnlineDataStatus(OnlineDataStatusEnum.RESTORING);

    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    return lock.lockRemoteRead() && lock.lockOnlineWrite();
  }

  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();

    //本地下载文件，下载到临时目录，然后把文件路径放入任务参数中，交给父类：数据还原服务，进行还原
    //这里的思路为，把文件从远程下载下来，再从本地恢复，而不是一边下载一边直接在内存中对接数据流进行恢复，
    //在数审曾经做过测试，“一边下载一边恢复”的时间要大于“下载完成后再从本地恢复”。而且“一边下载一边恢复”受网络波动的风险很大。
    Path downloadFile = null;
    try {
      downloadFile = this.downloadFile(dataPartition);
      dataTask.addTaskParam(BAK_FILE_PATH_PARAM, downloadFile.toString());
      super.execute(dataTask);
    } finally {
      if (downloadFile != null) {
        FileUtils.deleteQuietly(downloadFile.toFile());
      }
    }
  }

  /**
   * 从远程下载数据备份文件
   *
   * @param dataPartition 当前正在操作的数据分区
   *
   * @return java.nio.file.Path 下载下来的数据备份文件Path
   *
   * @author spike.wang
   * @date 2022/8/8 20:56
   */
  private Path downloadFile(DataPartition dataPartition) {
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    Path remoteFilePath = this.buildRemotePath(dataPartition);

    //本地缓存Path，下载下来的文件放入缓存目录中，用完即删
    String cachePath = appConfig.getCachePath();
    FileUtil.mkdir(cachePath);
    //生成临时文件，供下载时写入
    Path downloadTempPath = Path.of(cachePath,
        dataPartition.getDataPartitionDate() + "-" + IdUtil.simpleUUID() + ".bak");
    try (IFileClient fileClient = FileClientBuilder.buildClient(dataRemoteBackupConfig)) {
      //下载文件
      fileClient.downloadFile(remoteFilePath, downloadTempPath);
    } catch (FtpException e) {
      throw this.failed(e.getLocalizedMessage());
    }

    return downloadTempPath;
  }


  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    lock.unlockOnlineWrite();
    lock.unlockRemoteRead();
  }


  private Path buildRemotePath(DataPartition dataPartition) {
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    String dataRemoteBackupPath = dataRemoteBackupConfig.getDataRemoteBackupPath();
    String nodeId = this.appConfig.getDataManage().getNodeId();

    return dataPartition.getRemoteBackupPath(dataRemoteBackupPath, nodeId);
  }

}
