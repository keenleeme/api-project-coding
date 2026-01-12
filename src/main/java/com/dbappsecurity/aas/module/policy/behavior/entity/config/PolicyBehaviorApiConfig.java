package com.dbappsecurity.aas.module.policy.behavior.entity.config;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 行为策略指定API配置格格式类
 *
 * @author stream.shen
 * @ClassName PolicyBehaviorApiConfig.java
 * @createTime 2023/2/14 12:34:00
 */
@Data
@Accessors(chain = true)
public class PolicyBehaviorApiConfig {

  /**
   * api指定维度枚举
   */
  private PolicyBehaviorApiDimensionClassEnum apiDimensionClass;

  /**
   * 应用资源主键集合
   */
  private List<String> appIdList;

  /**
   * api类型集合
   */
  private List<String> apiTypeList;

  /**
   * api资源主键集合
   */
  private List<String> apiIdList;

  @Getter
  @AllArgsConstructor
  public enum PolicyBehaviorApiDimensionClassEnum {

    NONE(""),
    APP("app"),
    API_TYPE("apiType"),
    API_SPECIFY("apiSpecify"),
    DEST_DOMAIN("destDomain"),
    APP_STATUS("appStatus");

    @EnumValue
    @JsonValue
    private final String value;

    @Override
    public String toString() {
      return this.value;
    }

  }

}
