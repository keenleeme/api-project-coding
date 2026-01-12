package com.dbappsecurity.aas.config;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import oshi.SystemInfo;

/**
 * 数据管理（备份清理等）相关配置
 *
 * @author spike.wang
 * @ClassName DataManageConfig.java
 * @createTime 2022/7/27 22:28:00
 */
@Data
@Slf4j
public class DataManageConfig {

  /**
   * 数据本地备份基础目录
   */
  private String backupBasePath;

  /**
   * 数据维护任务执行的线程数量
   */
  private Integer taskThreadCount;

  /**
   * 任务最大保留数量
   */
  private Long taskMaxCount;

  /**
   * 数据备份加密key
   */
  private String backupSmKey;

  /**
   * clickhouse数据基础目录
   */
  private String clickhouseBasePath;

  /**
   * clickhouse在固态磁盘中的数据基础目录
   */
  private String clickhouseSSDBasePath;

  /**
   * 当前节点的ID，用于在FTP外送场景下同一个FTP服务器上区分各个节点
   */
  private String nodeId;


  /**
   * 当前节点的ID，用于在FTP外送场景下同一个FTP服务器上区分各个节点
   *
   * @return java.lang.String 当前节点的ID，用于在FTP外送场景下同一个FTP服务器上区分各个节点
   *
   * @author spike.wang
   * @date 2022/10/10 20:04
   */
  public String getNodeId() {
    this.initNodeId();

    return this.nodeId;
  }


  private void initNodeId() {
    if (CharSequenceUtil.isNotBlank(this.nodeId)) {
      return;
    }

    try {
      SystemInfo systemInfo = new SystemInfo();
      this.nodeId = systemInfo.getHardware().getComputerSystem().getHardwareUUID();
    } catch (Exception e) {
      log.warn("读取当前系统UUID失败，远程备份将无法区分多节点", e);
    }

    if (this.nodeId == null) {
      this.nodeId = "0";
    }

    log.info("数据备份节点ID已初始化为：{}", this.nodeId);
  }

}
