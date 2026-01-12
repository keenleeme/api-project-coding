package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 数据标签状态修改业务类
 *
 * @author zhen.li
 * @ClassName DataTagStatusBO.java
 * @createTime 2022/12/26 9:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagUpdateStatusBO implements Serializable {

  private static final long serialVersionUID = -7008796301659458328L;

  /**
   * 数据标签ID，多个用逗号拼接
   */
  @CommaList
  private String dataTagId;

  /**
   * 数据标签状态，启用 enable 停用 disable
   */
  private String dataTagStatus;

}
