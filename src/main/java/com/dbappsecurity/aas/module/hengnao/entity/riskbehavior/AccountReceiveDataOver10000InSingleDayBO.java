package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号获取数据单日超过10000业务员类
 *
 * @author zhen.li
 * @ClassName AccountReceiveDataOver10000InSingleDayBO.java
 * @createTime 2024/10/22 16:42:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountReceiveDataOver10000InSingleDayBO {

  /**
   * 行为风险ID
   */
  private String riskBehaviorId;

  /**
   * 审计日志总数
   */
  @JsonProperty("total_num")
  private Long totalNum;

  /**
   * 用户代理信息
   */
  @JsonProperty("user_agent")
  private List<UserAgentInfoVO> userAgent;

  /**
   * 风险类型
   */
  @JsonProperty("risk_type")
  private String riskType;

}
