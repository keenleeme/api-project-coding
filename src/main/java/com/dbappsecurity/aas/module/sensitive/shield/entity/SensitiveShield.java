package com.dbappsecurity.aas.module.sensitive.shield.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.regex.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 敏感数据掩码表
 *
 * @author stream.shen

 * @createTime 2024/10/10 15:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_sensitive_shield")
public class SensitiveShield extends Model<SensitiveShield> {

  private static final long serialVersionUID = 1L;

  /**
   * 敏感数据掩码主键ID
   */
  @CommaList
  @NotBlank(message = "敏感数据掩码主键ID(sensitiveShieldId)不能为空",groups = {UpdateGroup.class})
  @TableId(value = "sensitive_shield_id", type = IdType.ASSIGN_ID)
  private String sensitiveShieldId;

  /**
   * 敏感数据对应正则表达式
   */
  @NotBlank(message = "敏感数据对应正则表达式(sensitiveShieldRegex)不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("sensitive_shield_regex")
  private String sensitiveShieldRegex;

  /**
   * 敏感数据开始屏蔽位置
   */
  @NotNull(message = "敏感数据开始屏蔽位置(sensitiveShieldLocate)不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("sensitive_shield_locate")
  private Integer sensitiveShieldLocate;

  /**
   * 敏感数据屏蔽长度
   */
  @NotNull(message = "敏感数据屏蔽长度(sensitiveShieldLen)不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("sensitive_shield_len")
  private Integer sensitiveShieldLen;

  /**
   * 敏感数据掩码名称
   */
  @NotBlank(message = "敏感数据掩码名称(sensitiveShieldName)不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("sensitive_shield_name")
  private String sensitiveShieldName;

  /**
   * 敏感数据掩码名称(英文)
   */
  @JsonIgnore
  @TableField("sensitive_shield_name_en")
  private String sensitiveShieldNameEn;

  /**
   * 敏感数据掩码状态：disable 禁用 enable 启用
   */
  @NotNull(message = "敏感数据掩码状态(sensitiveShieldStatus)不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("sensitive_shield_status")
  private EnableStatusEnum sensitiveShieldStatus;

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
  @OrderByField
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  @TableField(exist = false)
  private Pattern pattern;

  public static final String SENSITIVE_SHIELD_ID = "sensitive_shield_id";

  public static final String SENSITIVE_SHIELD_REGEX = "sensitive_shield_regex";

  public static final String SENSITIVE_SHIELD_LOCATE = "sensitive_shield_locate";

  public static final String SENSITIVE_SHIELD_LEN = "sensitive_shield_len";

  public static final String SENSITIVE_SHIELD_NAME = "sensitive_shield_name";

  public static final String SENSITIVE_SHIELD_NAME_EN = "sensitive_shield_name_en";

  public static final String SENSITIVE_SHIELD_STATUS = "sensitive_shield_status";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  public Pattern getPattern() {
    if (this.pattern == null) {
      this.pattern = Pattern.compile(this.sensitiveShieldRegex);
    }
    return pattern;
  }

  @Override
  public Serializable pkVal() {
      return this.sensitiveShieldId;
  }

}
