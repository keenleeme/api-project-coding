package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API资源AI解读业务类
 *
 * @author zhen.li
 * @ClassName ResApiAiInterpretationBO.java
 * @createTime 2024/4/23 15:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiAiInterpretationBO {

  /**
   * API资源ID
   */
  @CommaList
  @NotBlank(message = "API资源ID不能为空")
  private String apiId;

  /**
   * 审计日志ID
   */
  @CommaList
  private String auditLogId;

}
