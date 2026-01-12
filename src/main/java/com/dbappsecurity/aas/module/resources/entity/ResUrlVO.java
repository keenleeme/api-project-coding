package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * URL资源 返回给前端的视图对象
 *
 * @author zhen.li
 * @createTime 2024/01/17 15:42:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResUrlVO extends ResUrl {

  /**
   * 应用状态
   */
  @ExcelProperty(converter = ResStatusConverter.class)
  private ResStatusEnum appStatus;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * URL部署域主键ID
   */
  private String urlDestDomainId;

  /**
   * URL访问域主键ID
   */
  private String urlSrcDomainId;

}
