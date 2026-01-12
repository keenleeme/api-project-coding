package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险热力图展示类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorHeatMapVO.java
 * @createTime 2023/9/14 10:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskBehaviorHeatMapVO implements Serializable {

  private static final long serialVersionUID = 5188818956722753270L;

  /**
   * 统计日期
   */
  private String statisticsDate;

  /**
   * 统计开始时间(毫秒)
   */
  private Long statisticsStartTimeLong;

  /**
   * 统计结束时间(毫秒)
   */
  private Long statisticsEndTimeLong;

  /**
   * 统计小时分段
   */
  private String statisticsHourSection;

  /**
   * 热力值
   */
  private Long heatValue;

}
