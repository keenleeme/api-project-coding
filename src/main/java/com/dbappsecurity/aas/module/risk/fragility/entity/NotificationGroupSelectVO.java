package com.dbappsecurity.aas.module.risk.fragility.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 通知方式下拉选择器
 *
 * @author zhen.li
 * @ClassName NotificationGroupSelectVO.java
 * @createTime 2022/12/29 15:16:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class NotificationGroupSelectVO implements Serializable {

  private static final long serialVersionUID = 3887533797942069527L;

  /**
   * 通知方式类型
   */
  private String notificationGroupChannel;

  /**
   * 通知方式集合
   */
  private List<NotificationGroupVO> notificationGroupVOList;

}
