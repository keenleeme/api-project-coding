package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号暴力破解业务类
 *
 * @author zhen.li
 * @ClassName AccountBruteForceBO.java
 * @createTime 2024/10/22 15:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountBruteForceBO {

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

  /**
   * 请求信息
   */
  private List<ReqPacketInfoVO> request;

  /**
   * 风险类型
   */
  @JsonProperty("risk_type")
  private String riskType;

}
