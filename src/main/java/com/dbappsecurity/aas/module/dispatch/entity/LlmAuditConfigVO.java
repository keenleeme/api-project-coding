package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.LlmTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * LLM审计配置视图对象
 *
 * @author system
 * @date 2024/12/22
 */
@Data
@Accessors(chain = true)
public class LlmAuditConfigVO {

  /**
   * 应用ID
   */
  private String appId;

  /**
   * LLM类型：Ollama|OpenAI|Dify
   */
  private LlmTypeEnum llmType;

}