package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.module.resources.service.ResFileAppConverter;
import com.dbappsecurity.aas.module.resources.service.ResFileAppStatusConverter;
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
public class ResFileExcelVO extends ResFile {


  /**
   * 应用名称(多个应用名称用英文逗号隔开)
   */
  @ExcelProperty(converter = ResFileAppConverter.class)
  private String appName;

  /**
   * 应用资源ID
   */
  @ExcelProperty(converter = ResFileAppConverter.class)
  private String appId;

  /**
   * 应用状态
   */
  @ExcelProperty(converter = ResFileAppStatusConverter.class)
  private String appStatus;

  /**
   * 应用IP:应用端口
   */
  @ExcelProperty(converter = ResFileAppConverter.class)
  private String appIpPort;

  /**
   * 应用层协议
   */
  @ExcelProperty(converter = ResFileAppConverter.class)
  private String protoApp;

  /**
   * 应用域名
   */
  @ExcelProperty(converter = ResFileAppConverter.class)
  private String appDomain;
}
