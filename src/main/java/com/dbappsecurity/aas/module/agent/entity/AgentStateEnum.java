package com.dbappsecurity.aas.module.agent.entity;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dbappsecurity.aas.i18n.I18N;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent状态枚举
 *
 * @author spike.wang
 * @ClassName AgentStateEnum.java
 * @createTime 2023/10/18 0:38:00
 */
@Getter
@AllArgsConstructor
public enum AgentStateEnum {

  /**
   * 正常运行
   */
  RUNNING("running", 1,"export.message.1001"),

  /**
   * 已挂起
   */
  SUSPENDED("suspended", 2,"export.message.1002"),

  /**
   * 已停止
   */
  STOPPED("stopped", 3,"export.message.1003"),

  /**
   * 因系统CPU使用率过高而挂起
   */
  SUSPENDED_DUE_TO_SYS_CPU("suspendedDueToSysCPU", 4,"export.message.1004"),

  /**
   * 因系统内存使用率过高而挂起
   */
  SUSPENDED_DUE_TO_SYS_MEM("suspendedDueToSysMem", 5, "export.message.1005"),

  /**
   * 因Agent的CPU使用率过高而挂起
   */
  SUSPENDED_DUE_TO_AGENT_CPU("suspendedDueToAgentCPU", 6, "export.message.1006"),

  /**
   * 因Agent内存使用率过高而挂起
   */
  SUSPENDED_DUE_TO_AGENT_MEM("suspendedDueToAgentMem", 7, "export.message.1007"),

  /**
   * 因系统读取IO过高而挂起
   */
  SUSPENDED_DUE_TO_SYS_READ_IO("suspendedDueToSysReadIO", 8, "export.message.1008"),

  /**
   * 因系统写入IO过高而挂起
   */
  SUSPENDED_DUE_TO_SYS_WRITE_IO("suspendedDueToSysWriteIO", 9, "export.message.1009"),

  /**
   * 已卸载
   */
  UNINSTALLED("uninstalled", 10, "export.message.1010"),

  /**
   * 数据连接异常
   */
  DATA_LINK_ERROR("dataLinkError", 101, "export.message.1011"),

  /**
   * 配置连接异常
   */
  CONFIG_LINK_ERROR("configLinkError", 102, "export.message.1012"),

  /**
   * 连接异常
   */
  LINK_ERROR("linkError", 103, "export.message.1013");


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
   * 描述键值
   */
  private final String description;

  /**
   * 根据状态码获取状态枚举
   *
   * @param stateCode 状态码
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentStateEnum> 对应的状态枚举
   *
   * @author spike.wang
   * @date 2023/11/1 10:06
   */
  public static Optional<AgentStateEnum> getByStateCode(Integer stateCode) {
    return Arrays.stream(AgentStateEnum.values())
        .filter(agentStateEnum -> agentStateEnum.getStateCode().equals(stateCode))
        .findFirst();
  }

  /**
   * 根据状态名称获取状态枚举
   *
   * @param stateName 状态名称
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentStateEnum> 对应的状态枚举
   *
   * @author spike.wang
   * @date 2023/11/1 10:07
   */
  public static Optional<AgentStateEnum> getByStateName(String stateName) {
    return Arrays.stream(AgentStateEnum.values())
        .filter(agentStateEnum -> agentStateEnum.getStateName().equals(stateName))
        .findFirst();
  }

  public static boolean isAgentStateError(AgentStateEnum stateEnum) {
    return ObjectUtil.equal(stateEnum, AgentStateEnum.DATA_LINK_ERROR)
        || ObjectUtil.equal(stateEnum, AgentStateEnum.CONFIG_LINK_ERROR)
        || ObjectUtil.equal(stateEnum, AgentStateEnum.LINK_ERROR);
  }

  public boolean isAgentStateError() {
    return isAgentStateError(this);
  }

  /**
   * 根据状态名称获取描述键值，转化为状态描述
   */
  public String getDescription() {
    return I18N.getMessage(this.description);
  }

}
