package com.dbappsecurity.aas.config;

import lombok.Data;

/**
 * 分布式相关配置
 *
 * @author spike.wang
 * @ClassName DistributedSystemConfig.java
 * @createTime 2023/9/5 14:52:00
 */
@Data
public class DistributedSystemConfig {

  /**
   * 分布式当前节点参数相关配置文件路径
   */
  private String currentNodeParamPath;

  /**
   * 分布式API调用参数文件路径
   */
  private String apiCallParamPath;




}
