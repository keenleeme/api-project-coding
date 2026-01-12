package com.dbappsecurity.aas.module.policy.ipNat.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Length;

/**
 *
 * ip nat 策略配置表
 *
 * @author stream.shen

 * @createTime 2023/03/29 17:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_ip_nat")
public class PolicyIpNat extends Model<PolicyIpNat> {

  private static final long serialVersionUID = 1L;

  /**
   * ip nat 配置主键ID
   */
  @NotNull(message = "ip nat配置策略主键不能为null",groups = {UpdateGroup.class, BatchEditGroup.class})
  @TableId(value = "policy_ip_nat_id", type = IdType.ASSIGN_ID)
  private String policyIpNatId;

  /**
   * XFF字段名称
   */
  @NotEmpty(message = "XFF字段名称不能为空",groups = {CreateGroup.class,UpdateGroup.class})
  @Length(max = 255,message = "XFFi字段名称长度不能超过255",groups = {CreateGroup.class,UpdateGroup.class})
  @TableField("policy_ip_nat_xff_key")
  private String policyIpNatXffKey;

  /**
   * 位置：{"place":0,"customPlace":10} place：0-自定义 1-首位 2 末尾，选择place为0时，customPlce保存自定义位置值
   */
  @TableField("policy_ip_nat_place")
  private String policyIpNatPlace;

  /**
   * ip nat 策略配置状态：enable 启用 disable 禁用
   */
  @OrderByField
  @NotNull(message = "ip nat配置策略状态必填", groups = {BatchEditGroup.class})
  @TableField("policy_ip_nat_status")
  private EnableStatusEnum policyIpNatStatus;

  /**
   * 优先级
   */
  @OrderByField
  @Null(message = "ip nat 策略配置优先级不可指定", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("policy_ip_nat_priority")
  private Integer policyIpNatPriority;

  /**
   * 排除账号范围：支持多个IP或IP段(英文逗号分隔)。例如：单个IP：192.168.1.10 IP地址段：192.168.1.1-192.168.1.255
   */
  @TableField("policy_ip_nat_ip_filter")
  private String policyIpNatIpFilter;

  /**
   * ip nat 策略配置来源：system系统内置 user用户添加
   */
  @OrderByField
  @Null(message = "ip nat 策略配置来源不可指定", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "policy_ip_nat_source",insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER )
  private SourceEnum policyIpNatSource;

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
   * 是否被删除：0未被删除 1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String POLICY_IP_NAT_ID = "policy_ip_nat_id";

  public static final String POLICY_IP_NAT_XFF_KEY = "policy_ip_nat_xff_key";

  public static final String POLICY_IP_NAT_PLACE = "policy_ip_nat_place";

  public static final String POLICY_IP_NAT_STATUS = "policy_ip_nat_status";

  public static final String POLICY_IP_NAT_PRIORITY = "policy_ip_nat_priority";

  public static final String POLICY_IP_NAT_IP_FILTER = "policy_ip_nat_ip_filter";

  public static final String POLICY_IP_NAT_SOURCE = "policy_ip_nat_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.policyIpNatId;
  }

}
