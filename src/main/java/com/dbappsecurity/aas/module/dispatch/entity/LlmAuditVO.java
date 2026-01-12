package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.resources.entity.ResApp;
import java.io.Serializable;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * LLM审计配置列表视图对象
 *
 * @author system
 * @date 2024/12/22
 */
@Data
@Accessors(chain = true)
public class LlmAuditVO implements Serializable {

  /**
   * 应用定义模式 ipPort、host、ipPortHost
   */
  private String appDefinitionMode;

  /**
   * 应用定义变更标识
   */
  private String appDefinitionSteps;

  /**
   * 应用对应大模型配置集合
   */
  private Map<String,List<AppLlmConfig>> appLlmConfigMapping;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class AppLlmConfig{

    public AppLlmConfig(ResApp resApp){
      this.urlPrefix = resApp.getUrlPrefix();
      this.appId = resApp.getAppId();
      this.llmType = resApp.getLlmType().getValue();
    }

    /**
     * URL前缀，可能为空字符串或者null
     */
    private String urlPrefix;

    /**
     * 应用主键ID
     */
    private String appId;

    /**
     * 大模型审计类型
     */
    private String llmType;

  }

}