package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 通知方式展示类
 *
 * @author zhen.li
 * @ClassName NotificationGroupVO.java
 * @createTime 2022/12/29 15:39:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class NotificationGroupVO implements Serializable {

  private static final long serialVersionUID = -4051050374593668120L;

  /**
   * 通知方式ID
   */
  private String notificationGroupId;

  /**
   * 通知方式名称
   */
  private String notificationGroupName;
}
