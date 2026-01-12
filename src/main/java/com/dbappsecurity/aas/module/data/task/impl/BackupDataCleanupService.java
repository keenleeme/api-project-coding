package com.dbappsecurity.aas.module.data.task.impl;

import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.LocalBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * 备份数据清理服务
 *
 * @author spike.wang
 * @ClassName BackupDataCleanupService.java
 * @createTime 2022/7/29 16:11:00
 */
@Slf4j
@Service
public class BackupDataCleanupService implements IDataTaskExecuteService {

  private final DataLockService dataLockService;


  public BackupDataCleanupService(DataLockService dataLockService) {
    this.dataLockService = dataLockService;
  }


  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.BACKUP_CLEANUP;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    if (dataPartition.getLocalBackupDataStatus() != LocalBackupDataStatusEnum.BACKED_UP) {
      //备份数据清理的要求：数据已备份
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "当前数据未备份，无法清理");
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    return lock.lockBackupWrite();
  }

  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();
    Path backupDir = dataPartition.getBackupDir();
    if (Files.exists(backupDir)) {
      //删除备份数据时，直接删除此备份数据对应的备份目录，备份目录是按照日期来创建的，此日期直接删除
      FileUtils.deleteQuietly(backupDir.toFile());
      dataTask.log("备份数据已删除");
    } else {
      dataTask.log("备份数据不存在，无需执行删除操作");
    }
  }

  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    lock.unlockBackupWrite();
  }

  @Override
  public void onSuccess(DataTask dataTask) {
    dataTask.getDataPartition().setLocalBackupDataStatus(LocalBackupDataStatusEnum.CLEARED);
  }

  @Override
  public void onFailed(DataTask dataTask) {
    //备份数据清理失败，不应该动任何已有状态
  }

}
