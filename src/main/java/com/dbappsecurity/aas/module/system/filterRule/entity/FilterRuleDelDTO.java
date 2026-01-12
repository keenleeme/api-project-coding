package com.dbappsecurity.aas.module.system.filterRule.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 过滤规则删除传输类
 *
 * @author zhen.li
 * @ClassName FilterRuleDelDTO.java
 * @createTime 2025/2/17 20:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class FilterRuleDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -7144730446695463511L;

  /**
   * 过滤规则ID
   */
  @CommaList
  @NotBlank(message = "过滤规则ID不能为空")
  private String filterRuleId;

}
