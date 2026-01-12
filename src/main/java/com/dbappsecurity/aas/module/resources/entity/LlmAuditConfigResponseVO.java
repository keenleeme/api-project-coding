package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.LlmTypeEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * LLM审计配置更新传输对象
 *
 * @author system
 * @date 2024/12/22
 */
@Data
@Accessors(chain = true)
public class LlmAuditConfigResponseVO implements Serializable {

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 大模型审计状态
   */
  private YesNoEnum llmAuditEnable;

  /**
   * 大模型类型
   */
  private LlmTypeEnum llmType;

}