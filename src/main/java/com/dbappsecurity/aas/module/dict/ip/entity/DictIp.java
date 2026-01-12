package com.dbappsecurity.aas.module.dict.ip.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * IP字典
 *
 * @author stream.shen
 * @createTime 2022/05/10 14:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_dict_ip")
public class DictIp extends Model<DictIp> {

  private static final long serialVersionUID = 1L;

  /**
   * IP字典主键ID
   */
  @NotBlank(message = "IP字典主键ID(ipDictId)必填", groups = {UpdateGroup.class})
  @TableId(value = "ip_dict_id", type = IdType.ASSIGN_ID)
  private String ipDictId;

  /**
   * IP字典名称
   */
  @NotBlank(message = "IP字典名称不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "ip_dict_name")
  private String ipDictName;

  /**
   * IP字典名称英文（仅供内置字典使用）
   */
  @TableField("ip_dict_name_en")
  private String ipDictNameEn;

  /**
   * IP字典备注说明
   */
  @TableField("ip_dict_comment")
  private String ipDictComment;

  /**
   * IP字典备注说明英文（仅供内置字典使用）
   */
  @TableField("ip_dict_comment_en")
  private String ipDictCommentEn;

  /**
   * IP字典表达式
   */
  @NotBlank(message = "IP字典名称不能为空或null", groups = {CreateGroup.class})
  @TableField(value = "ip_dict_expression", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String ipDictExpression;

  /**
   * IP字典来源：system系统内置，user用户添加
   */
  @TableField("ip_dict_source")
  private SourceEnum ipDictSource;

  /**
   * IP字典状态：enable启用，disable停用
   */
  @TableField("ip_dict_status")
  private String ipDictStatus;

  /**
   * IP字典指定地域名称
   */
  @TableField("ip_dict_region_name")
  private String ipDictRegionName;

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


  public static final String IP_DICT_ID = "ip_dict_id";

  public static final String IP_DICT_NAME = "ip_dict_name";

  public static final String IP_DICT_NAME_EN = "ip_dict_name_en";

  public static final String IP_DICT_COMMENT = "ip_dict_comment";

  public static final String IP_DICT_COMMENT_EN = "ip_dict_comment_en";

  public static final String IP_DICT_EXPRESSION = "ip_dict_expression";

  public static final String IP_DICT_SOURCE = "ip_dict_source";

  public static final String IP_DICT_STATUS = "ip_dict_status";

  public static final String IP_DICT_REGION_NAME = "ip_dict_region_name";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.ipDictName;
  }

}
