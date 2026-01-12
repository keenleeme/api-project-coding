package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * UA信息展示类
 *
 * @author zhen.li
 * @ClassName UserAgentInfoVO.java
 * @createTime 2024/9/25 15:51:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UserAgentInfoVO implements Serializable {

  @Serial
  private static final long serialVersionUID = 6901184108100715089L;

  /**
   * 用户代理名称
   */
  @JsonProperty("user_agent_name")
  private String userAgentName;

  /**
   * 用户代理数量
   */
  @JsonProperty("user_agent_num")
  private Long userAgentNum;

}
