package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号清单查询条件
 *
 * @author zhen.li
 * @ClassName ResAccountRiskQuery.java
 * @createTime 2023/3/21 15:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountRiskQuery extends UserAuthAssetQuery implements Serializable {

  private static final long serialVersionUID = 1177392637119546914L;

  /**
   * 账号生命周期
   */
  @NotNull(message = "账号生命周期不可为空")
  private ResLifeCycleEnum accountLifeCycle;

  @Valid
  @JsonUnwrapped
  private Pages<ResAccountRiskVO> pages;

}
