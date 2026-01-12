package com.dbappsecurity.aas.module.resources;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 资源统计系统配置表实体类
 *
 * @author stream.shen
 * @ClassName ResStatisticsSystemConfig.java
 * @createTime 2024/11/7 17:34:00
 */
@Data
@Accessors(chain = true)
public class ResStatisticsSystemConfig {

  private static final String RES_STATISTICS_CONFIG_GROUP = "resStatistics";

  /**
   * API资源统计游标
   */
  @SystemConfigField(group = RES_STATISTICS_CONFIG_GROUP, key = "apiStatisticsCursor")
  private String apiStatisticsCursor;

  /**
   * URL资源统计游标
   */
  @SystemConfigField(group = RES_STATISTICS_CONFIG_GROUP, key = "urlStatisticsCursor")
  private String urlStatisticsCursor;

  /**
   * APP资源统计游标
   */
  @SystemConfigField(group = RES_STATISTICS_CONFIG_GROUP, key = "appStatisticsCursor")
  private String appStatisticsCursor;

}
