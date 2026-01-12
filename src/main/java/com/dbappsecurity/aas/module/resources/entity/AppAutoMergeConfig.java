package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用自动合并配置
 *
 * @author stream.shen
 * @ClassName AppAutoMergeConfig.java
 * @createTime 2025/12/17 9:51:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AppAutoMergeConfig implements Serializable {

  public static final String CONFIG_GROUP = "appAutoMerge";

  @SystemConfigField(group = CONFIG_GROUP,key = "appAutoMergeEnable")
  private Integer appAutoMergeEnable;


}
