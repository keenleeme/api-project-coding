package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Agent 记录
 *
 * @author spike.wang
 * @createTime 2023/10/17 00:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_agent")
public class Agent extends Model<Agent> {

  private static final long serialVersionUID = 1L;

  /**
   * agent的ID
   */
  @OrderByField
  @TableId(value = "agent_id", type = IdType.ASSIGN_ID)
  private String agentId;

  /**
   * agent的IP
   */
  @OrderByField
  @TableField("agent_ip")
  private String agentIp;

  /**
   * agent的配置文件内容
   */
  @TableField("agent_config")
  private String agentConfig;

  /**
   * agent客户端的状态
   */
  @JsonProperty("agentState")
  @OrderByField(name = "agentState")
  @TableField("agent_client_state")
  private AgentStateEnum agentClientState;

  /**
   * agent服务端下发的状态命令
   */
  @TableField(value = "agent_state_cmd", updateStrategy = FieldStrategy.ALWAYS)
  private AgentStateCmdEnum agentStateCmd;

  /**
   * agent升级状态
   */
  @OrderByField
  @TableField("agent_upgrade_state")
  private AgentUpgradeStateEnum agentUpgradeState;

  /**
   * agent版本号
   */
  @OrderByField
  @TableField("agent_version")
  private String agentVersion;

  /**
   * agent客户端操作系统类型
   */
  @OrderByField
  @TableField("agent_system_type")
  private AgentSystemTypeEnum agentSystemType;

  /**
   * agent最后一次自检结果
   */
  @JsonIgnore
  @TableField("agent_self_check_result")
  private String agentSelfCheckResult;

  /**
   * agent最后一次控制命令下发时间
   */
  @JsonIgnore
  @TableField("agent_last_control_time")
  private LocalDateTime agentLastControlTime;

  /**
   * 创建时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  /**
   * agent标签列表
   */
  @TableField(exist = false)
  private List<AgentTag> agentTags;


  public static final String AGENT_ID = "agent_id";

  public static final String AGENT_IP = "agent_ip";

  public static final String AGENT_CONFIG = "agent_config";

  public static final String AGENT_CLIENT_STATE = "agent_client_state";

  public static final String AGENT_STATE_CMD = "agent_state_cmd";

  public static final String AGENT_UPGRADE_STATE = "agent_upgrade_state";

  public static final String AGENT_VERSION = "agent_version";

  public static final String AGENT_SYSTEM_TYPE = "agent_system_type";

  public static final String AGENT_SELF_CHECK_RESULT = "agent_self_check_result";

  public static final String AGENT_LAST_CONTROL_TIME = "agent_last_control_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.agentId;
  }

}
