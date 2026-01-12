package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 脆弱性策略查询条件类
 *
 * @author yunke.cao
 * @ClassName ResAppSplitRecordLogQuery.java
 * @createTime 2025/7/4 14:30:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppSplitRecordLogQuery implements Serializable {

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 拆分规则
   */
  private String appSplitRuleCondition;

  /**
   * 分页查询数据
   */
  @Valid
  @JsonUnwrapped
  private Pages<ResAppSplitRecordLogVO> pages;

}
