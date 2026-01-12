package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Agent升级回退状态分页结果
 *
 * @author spike.wang
 * @ClassName AgentUpgradePageVO.java
 * @createTime 2023/10/18 16:14:00
 */
@Data
@Accessors(chain = true)
public class AgentUpgradePageVO implements Serializable {

  /**
   * agent升级中的数量
   */
  private Long agentUpgradeInProgressCount;

  /**
   * agent升级成功数量
   */
  private Long agentUpgradeSuccessCount;

  /**
   * agent升级失败数量
   */
  private Long agentUpgradeFailedCount;

  /**
   * agent回退中的数量
   */
  private Long agentRollbackInProgressCount;

  /**
   * agent回退成功数量
   */
  private Long agentRollbackSuccessCount;

  /**
   * agent回退失败数量
   */
  private Long agentRollbackFailedCount;

  /**
   * 分页数据
   */
  @JsonUnwrapped
  private Pages<Agent> pages;


}
