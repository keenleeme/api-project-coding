package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.io.Serializable;
import lombok.Data;

/**
 * 应用拆分规则前端视图类
 *
 * @author stream.shen
 * @ClassName ResAppSplitRuleVO.java
 * @createTime 2025/7/7 10:40:00
 */
@Data
public class ResAppSplitRuleVO implements Serializable {

  /**
   * 应用ID
   */
  private String appId;

  /**
   * 应用拆分规则条件
   */
  private String appSplitRuleCondition;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用状态 不重要/unimportant、确认/confirmed、关键/pivotal、/未标识/unidentified
   */
  private ResStatusEnum appStatus;

}
