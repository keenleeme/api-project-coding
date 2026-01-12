package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 账号资源信息 业务bean对象
 *
 * @author zhen.li
 * @ClassName ResAccountBO.java
 * @createTime 2022/8/29 13:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountBO implements Serializable {

  private static final long serialVersionUID = 8960894757379918226L;

  /**
   * 账号资源ID
   */
  @NotNull
  private Long accountId;

  /**
   * 账号备注说明
   */
  private String accountComment;

}
