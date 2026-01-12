package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Agent标签
 *
 * @author spike.wang
 * @createTime 2025/05/20 15:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_agent_tag")
public class AgentTag extends Model<AgentTag> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * Agent标签ID
   */
  @TableId(value = "agent_tag_id", type = IdType.ASSIGN_ID)
  private String agentTagId;

  /**
   * Agent标签名称
   */
  @TableField(value = "agent_tag_name")
  private String agentTagName;

  /**
   * 创建时间
   */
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


  public static final String AGENT_TAG_ID = "agent_tag_id";

  public static final String AGENT_TAG_NAME = "agent_tag_name";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.agentTagName;
  }

}
