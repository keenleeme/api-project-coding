package com.dbappsecurity.aas.module.api.type.mark.entity;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * API类型打标规则 业务bean对象
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ApiTypeMarkRuleBO extends ApiTypeMarkRule {

  /**
   * API类型规则主键ID(用于避免产生循环引用)
   */
  private String apiTypeMarkRuleIdAvoidLoops;


}
