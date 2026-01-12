package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账号资源信息 返回给前端的视图对象
 *
 * @author zhen.li
 * @ClassName ResAccountVO.java
 * @createTime 2022/8/29 10:42:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountVO implements Serializable {

  private static final long serialVersionUID = -5766420764237522037L;

  /**
   * 账号资源ID
   */
  private String accountId;

  /**
   * 账号资源内容
   */
  private String accountValue;

  /**
   * 账号备注说明
   */
  private String accountComment;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  private String rspDataTagName;

  /**
   * 发现时间（Unix时间戳毫秒）
   */
  @OrderByField(name = "discoverTime", orderSql = "discoverTime")
  private LocalDateTime discoverTime;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 最近活跃时间（Unix时间戳毫秒）
   */
  @OrderByField(name = "lastActiveTime", orderSql = "lastActiveTime")
  private LocalDateTime lastActiveTime;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * 应用状态
   */
  @ExcelProperty(converter = ResStatusConverter.class)
  private ResStatusEnum appStatus;

  /**
   * 应用IP端口
   */
  private String appIpPort;

  /**
   * 应用IP
   */
  private String appIp;

  /**
   * 应用端口
   */
  private String appPort;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * 账号资源状态
   */
  private ResLifeCycleEnum accountLifeCycle;

  /**
   * 组织架构ID
   */
  private String departmentId;

  /**
   * 组织架构
   */
  private String departmentName;

}
