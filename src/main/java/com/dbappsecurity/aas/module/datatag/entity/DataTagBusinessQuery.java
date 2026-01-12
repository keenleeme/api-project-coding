package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 业务数据标签查询类
 *
 * @author zhen.li
 * @ClassName DataTagBusinessQuery.java
 * @createTime 2024/7/19 9:26:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagBusinessQuery implements Serializable {

  @Serial
  private static final long serialVersionUID = -9091405425167952901L;

  /**
   * 业务数据标签名称
   */
  private String dataTagBusinessName;

  /**
   * 业务数据标签描述
   */
  private String dataTagBusinessDesc;

  /**
   * 业务数据标签状态 enable: 启用 disable: 禁用
   */
  private String dataTagBusinessStatus;

  /**
   * 业务数据标签来源 system：系统内置 user：用户添加
   */
  private String dataTagBusinessSource;

  @Valid
  @JsonUnwrapped
  private Pages<DataTagBusinessVO> pages;

}
