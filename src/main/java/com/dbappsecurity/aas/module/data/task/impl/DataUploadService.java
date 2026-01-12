package com.dbappsecurity.aas.module.data.task.impl;

import cn.hutool.extra.ftp.FtpException;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.client.FileClientBuilder;
import com.dbappsecurity.aas.module.data.client.IFileClient;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.LocalBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.RemoteBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据上传服务
 *
 * @author spike.wang
 * @ClassName DataUploadService.java
 * @createTime 2022/8/1 14:16:00
 */
@Slf4j
@Service
public class DataUploadService implements IDataTaskExecuteService {

  /**
   * 任务参数：数据远程备份状态。数据开始上传时备份此状态到任务参数中，当数据上传失败时，可根据此状态进行还原
   */
  private static final String OLD_REMOTE_BACKUP_STATUS_PARAM = "oldUploadStatus";


  private final DataLockService dataLockService;

  private final DataConfigService dataConfigService;

  private final DataManageConfig dataManageConfig;


  public DataUploadService(DataLockService dataLockService, DataConfigService dataConfigService, AppConfig appConfig) {
    this.dataLockService = dataLockService;
    this.dataConfigService = dataConfigService;
    this.dataManageConfig = appConfig.getDataManage();
  }

  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.UPLOAD;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    //任务类型为数据上传，要求备份数据存在
    if (dataPartition.getLocalBackupDataStatus() != LocalBackupDataStatusEnum.BACKED_UP) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED,
          (Object) "数据 " + dataPartition.getDataPartitionDate().toString() + " 未备份，无法外送");
    }

    //任务类型为数据上传，要求备份配置为启用
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    Integer dataRemoteBackupEnable = dataRemoteBackupConfig.getDataRemoteBackupEnable();
    if (dataRemoteBackupEnable == null || dataRemoteBackupEnable != 1) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "备份服务器配置状态未启用，无法外送");
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    //备份当前的数据远程备份状态到任务参数中，一旦任务执行失败，根据数据远程备份状态进行还原
    DataPartition dataPartition = dataTask.getDataPartition();
    RemoteBackupDataStatusEnum remoteBackupDataStatus = dataPartition.getRemoteBackupDataStatus();
    dataTask.addTaskParam(OLD_REMOTE_BACKUP_STATUS_PARAM, remoteBackupDataStatus.name());
    dataPartition.setRemoteBackupDataStatus(RemoteBackupDataStatusEnum.UPLOADING);

    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    return lock.lockBackupRead() && lock.lockRemoteWrite();
  }


  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();
    Path backupFilePath = dataPartition.getBackupFilePath();
    if (!Files.exists(backupFilePath)) {
      throw this.failed("备份文件不存在");
    }

    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    //这里是不校验数据远程备份的开关，能走到这一步说明之前数据已经在自动上传了，或者是人工上传的
    String dataRemoteBackupPath = dataRemoteBackupConfig.getDataRemoteBackupPath();
    Path remoteFilePath = dataPartition.getRemoteBackupPath(dataRemoteBackupPath, this.dataManageConfig.getNodeId());
    try (IFileClient fileClient = FileClientBuilder.buildClient(dataRemoteBackupConfig)) {
      fileClient.uploadFile(backupFilePath, remoteFilePath);
    } catch (FtpException e) {
      throw this.failed(e.getLocalizedMessage());
    }
  }


  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    lock.unlockBackupRead();
    lock.unlockRemoteWrite();
  }

  @Override
  public void onSuccess(DataTask dataTask) {
    dataTask.getDataPartition().setRemoteBackupDataStatus(RemoteBackupDataStatusEnum.UPLOADED);
  }

  @Override
  public void onFailed(DataTask dataTask) {
    //执行失败，取出任务中备份的数据远程备份状态，进行还原
    Optional<Object> oldRemoteBackupStatus = dataTask.getTaskParam(OLD_REMOTE_BACKUP_STATUS_PARAM);
    oldRemoteBackupStatus.map(Objects::toString)
        .map(s -> Enum.valueOf(RemoteBackupDataStatusEnum.class, s))
        .ifPresent(status -> dataTask.getDataPartition().setRemoteBackupDataStatus(status));
  }
}
