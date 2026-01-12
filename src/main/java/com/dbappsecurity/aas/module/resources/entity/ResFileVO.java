package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 文件资源 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResFileVO extends ResFile {


  /**
   * 应用名称(多个应用名称用英文逗号隔开)
   */
  private String appName;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * 应用状态
   */
  private String appStatus;

  /**
   * 应用IP
   */
  private String appIpPort;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * 应用域名
   */
  private String appDomain;

}
