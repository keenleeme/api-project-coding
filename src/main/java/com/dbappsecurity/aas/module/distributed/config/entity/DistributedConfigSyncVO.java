package com.dbappsecurity.aas.module.distributed.config.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 分布式配置同步状态表示
 *
 * @author spike.wang
 * @ClassName DistributedConfigSyncVO.java
 * @createTime 2023/8/30 16:54:00
 */
@Data
@Accessors(chain = true)
public class DistributedConfigSyncVO implements Serializable {

  /**
   * 同步状态：可以同步
   */
  public static final String STATUS_CAN_SYNC = "canSync";

  /**
   * 同步状态：同步中
   */
  public static final String STATUS_SYNCING = "syncing";

  /**
   * 节点ID列表
   */
  @CommaList
  private String dmNodeIds;

  /**
   * 节点名称列表
   */
  private String dmNodeNames;

  /**
   * 配置同步状态
   */
  private String dmConfigSyncStatus;

  /**
   * 配置同步开始时间戳
   */
  private Long dmConfigSyncStartTime;

  /**
   * 配置同步状态描述
   */
  private String dmConfigSyncStatusDesc;


}
