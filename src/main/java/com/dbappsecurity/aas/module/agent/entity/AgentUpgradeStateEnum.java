package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent升级状态枚举
 *
 * @author spike.wang
 * @ClassName AgentUpgradeStateEnum.java
 * @createTime 2023/10/18 0:42:00
 */
@Getter
@AllArgsConstructor
public enum AgentUpgradeStateEnum {

  /**
   * 任务初始化
   */
  TASK_INIT("taskInit", -1),

  /**
   * 升级开始
   */
  UPGRADE_STARTED("upgradeStarted", 0),

  /**
   * 升级开始执行
   */
  UPGRADE_IN_PROGRESS("upgradeInProgress", 1),

  /**
   * 升级超时
   */
  UPGRADE_TIMED_OUT("upgradeTimedOut", 2),

  /**
   * 升级成功
   */
  UPGRADE_SUCCESS("upgradeSuccess", 3),

  /**
   * 升级失败
   */
  UPGRADE_FAILED("upgradeFailed", 4),

  /**
   * 已是最新版本，无需升级
   */
  UPGRADE_INVALID("upgradeInvalid", 5),

  /**
   * 回退开始
   */
  ROLLBACK_STARTED("rollbackStarted", 6),

  /**
   * 回退开始执行
   */
  ROLLBACK_IN_PROGRESS("rollbackInProgress", 7),

  /**
   * 回退成功
   */
  ROLLBACK_SUCCESS("rollbackSuccess", 8),

  /**
   * 回退超时
   */
  ROLLBACK_TIMED_OUT("rollbackTimedOut", 9),

  /**
   * 回退失败
   */
  ROLLBACK_FAILED("rollbackFailed", 10),

  /**
   * 无可用版本以供回退
   */
  ROLLBACK_INVALID("rollbackInvalid", 11),

  /**
   * 版本不支持升级
   */
  UPGRADE_NOT_SUPPORTED("upgradeNotSupported", 12),

  /**
   * 版本不支持回退
   */
  ROLLBACK_NOT_SUPPORTED("rollbackNotSupported", 13),

  /**
   * 升级连接异常
   */
  UPGRADE_CONNECTION_FAILED("upgradeConnectionFailed",14),

  /**
   * 回退连接异常
   */
  ROLLBACK_CONNECTION_FAILED("rollbackConnectionFailed",15),

  ;

  /**
   * 状态名称
   */
  @JsonValue
  @EnumValue
  private final String stateName;

  /**
   * 状态码
   */
  private final Integer stateCode;


  /**
   * 根据状态码获取状态枚举
   *
   * @param stateCode 状态码
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentUpgradeStateEnum> 对应的状态枚举
   *
   * @author spike.wang
   * @date 2023/11/1 10:06
   */
  public static Optional<AgentUpgradeStateEnum> getByStateCode(Integer stateCode) {
    return Arrays.stream(AgentUpgradeStateEnum.values())
        .filter(agentStateEnum -> agentStateEnum.getStateCode().equals(stateCode))
        .findFirst();
  }

  /**
   * 根据状态名称获取状态枚举
   *
   * @param stateName 状态名称
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentUpgradeStateEnum> 对应的状态枚举
   *
   * @author spike.wang
   * @date 2023/11/1 10:07
   */
  public static Optional<AgentUpgradeStateEnum> getByStateName(String stateName) {
    return Arrays.stream(AgentUpgradeStateEnum.values())
        .filter(agentStateEnum -> agentStateEnum.getStateName().equals(stateName))
        .findFirst();
  }

}
