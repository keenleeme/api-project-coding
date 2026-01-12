package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 人工划分策略查询类
 *
 * @author zhen.li
 * @ClassName PolicyArtificialDivisionQuery.java
 * @createTime 2024/1/11 11:12:00
 */
@Data
@Accessors(chain = true)
public class PolicyArtificialDivisionQuery extends UserAuthAssetQuery {

  /**
   * 人工划分策略资源类型
   */
  private String resourceType;

  /**
   * API/URL接口路径
   */
  private String apiPath;

  /**
   * API名称
   */
  private String apiName;

  /**
   * 应用名称
   */
  private String appName;

  @Valid
  @JsonUnwrapped
  private Pages<PolicyArtificialDivisionVO> pages;


}
