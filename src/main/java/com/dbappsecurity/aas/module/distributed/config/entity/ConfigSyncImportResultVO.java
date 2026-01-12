package com.dbappsecurity.aas.module.distributed.config.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 分布式配置导入结果VO
 *
 * @author spike.wang
 * @ClassName ConfigSyncImportResultVO.java
 * @createTime 2023/9/14 15:41:00
 */
@Data
@Accessors(chain = true)
public class ConfigSyncImportResultVO implements Serializable {

  /**
   * 配置同步导入结果
   */
  private String configSyncImportResult;

  /**
   * 配置同步导入耗时
   */
  private Long configSyncImportCost;



}
