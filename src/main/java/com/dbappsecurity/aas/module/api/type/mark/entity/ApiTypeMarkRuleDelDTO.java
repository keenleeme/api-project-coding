package com.dbappsecurity.aas.module.api.type.mark.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API类型打标规则删除传输类
 *
 * @author zhen.li
 * @ClassName ApiTypeMarkRuleDelDTO.java
 * @createTime 2025/2/18 9:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ApiTypeMarkRuleDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -7168444500661015185L;

  /**
   * API类型打标规则ID
   */
  @CommaStr2List
  private List<Long> apiTypeMarkRuleId;

  /**
   * 清理历史API类型打标数据标识：0否 1是
   */
  private Integer isClearHistoryApiTypeMark = 1;

}
