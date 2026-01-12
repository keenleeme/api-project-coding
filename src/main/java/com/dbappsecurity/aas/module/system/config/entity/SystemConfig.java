package com.dbappsecurity.aas.module.system.config.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 系统配置
 *
 *
 * @author spike.wang

 * @createTime 2022/06/07 13:57:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_system_config")
public class SystemConfig extends Model<SystemConfig> {

  private static final long serialVersionUID = 1L;

  /**
   * 系统配置主键ID
   */
  @TableId(value = "system_config_id", type = IdType.ASSIGN_ID)
  private String systemConfigId;

  /**
   * 系统配置组
   */
  @TableField(value = "system_config_group", updateStrategy = FieldStrategy.NEVER)
  private String systemConfigGroup;

  /**
   * 系统配置键
   */
  @TableField(value = "system_config_key", updateStrategy = FieldStrategy.NEVER)
  private String systemConfigKey;

  /**
   * 系统配置值
   */
  @TableField("system_config_value")
  private String systemConfigValue;

  /**
   * 系统配置默认值
   */
  @TableField(value = "system_config_default_value", updateStrategy = FieldStrategy.NEVER)
  private String systemConfigDefaultValue;

  /**
   * 系统配置描述
   */
  @TableField(value = "system_config_desc", updateStrategy = FieldStrategy.NEVER)
  private String systemConfigDesc;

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


  public static final String SYSTEM_CONFIG_ID = "system_config_id";

  public static final String SYSTEM_CONFIG_GROUP = "system_config_group";

  public static final String SYSTEM_CONFIG_KEY = "system_config_key";

  public static final String SYSTEM_CONFIG_VALUE = "system_config_value";

  public static final String SYSTEM_CONFIG_DEFAULT_VALUE = "system_config_default_value";

  public static final String SYSTEM_CONFIG_DESC = "system_config_desc";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.systemConfigKey;
  }

}
