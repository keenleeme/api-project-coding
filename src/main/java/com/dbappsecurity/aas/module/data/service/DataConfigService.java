package com.dbappsecurity.aas.module.data.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataCleanupConfig;
import com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据维护配置相关服务
 *
 * @author spike.wang
 * @ClassName DataConfigService.java
 * @createTime 2022/7/22 15:34:00
 */
@Slf4j
@Service
public class DataConfigService {

  private final SystemConfigService systemConfigService;

  public DataConfigService(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /***
   * 获取数据清理配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataCleanupConfig 数据清理配置
   * @author spike.wang
   * @date 2022/7/22 16:23
   */
  public DataCleanupConfig getCleanupConfig() {
    return this.systemConfigService.getConfigBean(DataCleanupConfig.class);
  }

  /**
   * 更新数据清理配置
   *
   * @param newConfig 新的配置对象
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataCleanupConfig 更新后的配置对象
   *
   * @author spike.wang
   * @date 2022/7/24 18:19
   */
  public DataCleanupConfig updateCleanupConfig(DataCleanupConfig newConfig) {
    DataCleanupConfig oldConfig = this.getCleanupConfig();
    Integer allDataMaxPercent = oldConfig.getAllDataMaxPercent();
    Integer backupMaxPercent = newConfig.getBackupMaxPercent();
    Integer onlineMaxPercent = newConfig.getOnlineMaxPercent();
    int currentAllDataPercent = onlineMaxPercent + backupMaxPercent;
    if (currentAllDataPercent > allDataMaxPercent) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.ONLINE_BACKUP_DATA_CONFIG_TOO_BIG, allDataMaxPercent,
          currentAllDataPercent);
    }
    this.systemConfigService.updateByConfigBean(newConfig);

    return newConfig;
  }


  /**
   * 获取数据本地备份配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig 数据本地备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 18:44
   */
  public DataLocalBackupConfig getDataLocalBackupConfig() {
    return this.systemConfigService.getConfigBean(DataLocalBackupConfig.class);
  }

  /**
   * 更新数据本地备份配置
   *
   * @param dataLocalBackupConfig 待更新的数据本地备份配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataLocalBackupConfig 更新后的数据本地备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 18:46
   */
  public DataLocalBackupConfig updateDataLocalBackupConfig(DataLocalBackupConfig dataLocalBackupConfig) {
    dataLocalBackupConfig = this.systemConfigService.updateByConfigBean(dataLocalBackupConfig);
    EventPublisher.publishEvent(dataLocalBackupConfig);

    return dataLocalBackupConfig;
  }

  /**
   * 获取数据远程备份配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig 数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:00
   */
  public DataRemoteBackupConfig getDataRemoteBackupConfig() {
    return this.systemConfigService.getConfigBean(DataRemoteBackupConfig.class);
  }

  /**
   * 更新数据远程备份配置
   *
   * @param dataRemoteBackupConfig 数据远程备份配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig 更新后的数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:01
   */
  public DataRemoteBackupConfig updateDateRemoteBackupConfig(DataRemoteBackupConfig dataRemoteBackupConfig) {
    Integer dataRemoteBackupEnable = dataRemoteBackupConfig.getDataRemoteBackupEnable();
    if (dataRemoteBackupEnable == null) {
      dataRemoteBackupEnable = 0;
      dataRemoteBackupConfig.setDataRemoteBackupEnable(dataRemoteBackupEnable);
    }
    if (dataRemoteBackupEnable == 1) {
      if (CharSequenceUtil.isBlank(dataRemoteBackupConfig.getDataRemoteBackupHost())) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "IP不能为空");
      }
      Integer dataRemoteBackupPort = dataRemoteBackupConfig.getDataRemoteBackupPort();
      if (dataRemoteBackupPort == null || dataRemoteBackupPort < 1 || dataRemoteBackupPort > 65535) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "端口必须为1-65535之间的数字");
      }
      if (CharSequenceUtil.isBlank(dataRemoteBackupConfig.getDataRemoteBackupUsername())) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "用户名不能为空");
      }
      if (CharSequenceUtil.isBlank(dataRemoteBackupConfig.getDataRemoteBackupPath())) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "上传目录不能为空");
      }
    }
    return this.systemConfigService.updateByConfigBean(dataRemoteBackupConfig);
  }

  /**
   * 重置数据远程备份配置
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig 重置后的数据远程备份配置
   *
   * @author spike.wang
   * @date 2022/7/24 23:08
   */
  public DataRemoteBackupConfig resetDataRemoteBackupConfig() {
    return this.systemConfigService.resetConfigBean(DataRemoteBackupConfig.class);
  }

}
