package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * API自动合并策略配置表
 *
 *
 * @author zhen.li

 * @createTime 2023/07/03 09:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_api_merge_policy")
public class ResApiMergePolicy extends Model<ResApiMergePolicy> {

  private static final long serialVersionUID = 1L;

  /**
   * API自动合并策略表主键ID
   */
  @TableId(value = "api_merge_policy_id", type = IdType.ASSIGN_ID)
  private String apiMergePolicyId;

  /**
   * API自动合并策略名称
   */
  @TableField(value = "api_merge_policy_name")
  private String apiMergePolicyName;

  /**
   * API自动合并策略备注
   */
  @TableField("api_merge_policy_comment")
  private String apiMergePolicyComment;

  /**
   * API自动合并策略详细配置
   * 正则表达式配置
   * {
   *     "policy_class": "regex", // 正则匹配
   *     "policy_config": {
   *         "expression": "^[\\d-_]+$" // 正则表达式
   *     }
   * }
   * {
   *     "policy_class": "keyword", // 关键字匹配
   *     "policy_config": {
   *         "keyword_name": "支付方式", // 关键字
   *         "keyword_included": "true" // 是否包含 true 包含 false 排除
   *     }
   * }
   */
  @TableField("api_merge_policy_config")
  private String apiMergePolicyConfig;

  /**
   * API自动合并策略状态 enable 启用；disable 禁用
   */
  @TableField("api_merge_policy_status")
  private StatusEnum apiMergePolicyStatus;

  /**
   * API自动合并策略来源 system 系统内置；user 用户自定义
   */
  @TableField("api_merge_policy_source")
  private SourceEnum apiMergePolicySource;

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


  public static final String API_MERGE_POLICY_ID = "api_merge_policy_id";

  public static final String API_MERGE_POLICY_NAME = "api_merge_policy_name";

  public static final String API_MERGE_POLICY_COMMENT = "api_merge_policy_comment";

  public static final String API_MERGE_POLICY_CONFIG = "api_merge_policy_config";

  public static final String API_MERGE_POLICY_STATUS = "api_merge_policy_status";

  public static final String API_MERGE_POLICY_SOURCE = "api_merge_policy_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.apiMergePolicyName;
  }

}
