package com.dbappsecurity.aas.module.dispatch.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用名称自动提取配置视图类
 *
 * @author stream.shen
 * @ClassName AppNameFindConfig.java
 * @createTime 2024/2/26 16:12:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AppNameFindConfigVO implements Serializable {

  /**
   * 是否开启应用名称自动识别 0-不开启 1-开启
   */
  private Integer autoFindEnable;

  /**
   * 识别规则内容
   */
  private RuleInfoVO ruleList;

  @Data
  @Accessors(chain = true)
  public static class RuleInfoVO implements Serializable{

    /**
     * 包含的词
     */
    private String containKeys;

    /**
     * 不包含的词
     */
    private String notContainKeys;

  }

}
