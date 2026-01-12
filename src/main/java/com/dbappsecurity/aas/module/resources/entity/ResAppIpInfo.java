package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用IP信息业务类
 *
 * @author zhen.li
 * @ClassName ResAppInfo.java
 * @createTime 2024/7/18 10:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppIpInfo {

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * 应用资源的IP信息,多个以逗号隔开
   */
  private String appIp;

}
