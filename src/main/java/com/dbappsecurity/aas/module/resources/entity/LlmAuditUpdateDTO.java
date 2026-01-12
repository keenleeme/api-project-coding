package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.LlmTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class LlmAuditUpdateDTO {

    /**
     * 应用ID
     */
    @NotBlank(message = "应用ID不能为空")
    private String appId;

    /**
     * 是否开启大模型审计：0-关闭 1-开启
     */
    @NotNull(message = "LLM审计启用状态不能为空")
    private YesNoEnum llmAuditEnable;

    /**
     * 大模型类型：Ollama|OpenAI|Dify
     */
    private LlmTypeEnum llmType;

}