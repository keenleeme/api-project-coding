package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 脆弱性风险详情展示类
 *
 * @author zhen.li
 * @ClassName RiskFragilityDetailVO.java
 * @createTime 2022/12/8 15:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RiskFragilityDetailVO implements Serializable {

  private static final long serialVersionUID = -5870942959040761548L;

  /**
   * 脆弱性风险信息
   */
  private RiskFragilityVO riskFragility;

  /**
   * 告警日志信息
   */
  private AlarmLog riskFragilityAlarmLog;

  /**
   * 脆弱性风险处置信息
   */
  private List<RiskFragilityHandleLogVO> riskFragilityHandleLogs;

}
