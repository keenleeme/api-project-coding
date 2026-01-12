package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号行为清单查询条件
 *
 * @author zhen.li
 * @ClassName ResAccountRiskBehaviorQuery.java
 * @createTime 2023/3/21 15:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountRiskBehaviorQuery implements Serializable {

  private static final long serialVersionUID = 7603216160385314583L;

  /**
   * 账号ID
   */
  @NotNull(message = "账号ID不可为空")
  private String accountId;

  /**
   * 账号资源内容
   */
  private String accountValue;

  /**
   * 应用IP
   */
  private String appIp;

  /**
   * 应用端口
   */
  private String appPort;

  @Valid
  @JsonUnwrapped
  private Pages<ResAccountRiskBehaviorVO> pages;

}
