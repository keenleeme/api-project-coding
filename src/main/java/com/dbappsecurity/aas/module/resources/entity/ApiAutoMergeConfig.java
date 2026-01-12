package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * API自动合并配置信息
 *
 * @author zhen.li
 * @ClassName ApiAutoMergeConfig.java
 * @createTime 2023/6/28 15:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class ApiAutoMergeConfig implements Serializable {

  private static final long serialVersionUID = 3677854157353243331L;

  public static final String CONFIG_GROUP = "apiAutoMerge";

  /**
   * API自动合并阈值
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiAutoMergeThreshold")
  private String apiAutoMergeThreshold;

  /**
   * API自动合并是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiAutoMergeEnable")
  private String apiAutoMergeEnable;

}
