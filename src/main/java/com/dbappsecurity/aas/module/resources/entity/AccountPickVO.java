package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickSourceEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账号提取配置 返回给前端的视图对象
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Data

public class AccountPickVO implements Serializable {

  private static final long serialVersionUID = 1L;
  /**
   * 账号提取配置ID
   */
  private String accountPickId;

  /**
   * 账号提取配置状态：1启用，0禁用
   */
  private AccountPickStatusEnum accountPickStatus;

  /**
   * 账号提取配置来源
   */
  private AccountPickSourceEnum accountPickSource;

  /**
   * 账号提取配置创建时间戳（Unix毫秒）
   */
  private LocalDateTime accountPickCreateTime;

  /**
   * 账号提取位置配置
   */
  private String accountPickLocation;

  /**
   * 账号登录凭证位置配置
   */
  private String accountTokenLocation;

  /**
   * 账号提取配置注释说明
   */
  private String accountPickComment;

  /**
   * 应用ID(多个应用名称用英文逗号隔开)
   */
  private String appId;

  /**
   * 应用名称(多个应用名称用英文逗号隔开)
   */
  private String appName;

  /**
   * 应用状态
   */
  private String appStatus;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * API ID(多个应用名称用英文逗号隔开)
   */
  private String apiId;

  /**
   * API名称
   */
  private String apiName;

  /**
   * API接口路径
   */
  private String apiPath;

  /**
   * API类型
   */
  private String apiType;

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * 应用的IP端口列表，IP与端口之间用下划线分割，多组IP端口之间用逗号分隔
   */
  private String appIpPort;

  /**
   * 涉及的API的段落信息
   */
  private String apiPathSegments;

}
