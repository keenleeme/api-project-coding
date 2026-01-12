package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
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
 * 脆弱性风险已修复数量记录表
 *
 *
 * @author zhen.li

 * @createTime 2023/03/29 16:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_risk_fragility_repaired_num_record")
public class RiskFragilityRepairedNumRecord extends Model<RiskFragilityRepairedNumRecord> {

  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.ASSIGN_ID)
  private String id;

  /**
   * 统计日期
   */
  @TableField("statistics_date")
  private LocalDateTime statisticsDate;

  /**
   * 已修复数量
   */
  @TableField("repaired_num")
  private Long repairedNum;

  /**
   * 新增已修复数量
   */
  @TableField("increasing_num")
  private Long increasingNum;

  /**
   * 应用主键ID
   */
  @TableField("app_id")
  private String appId;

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


  public static final String ID = "id";

  public static final String STATISTICS_DATE = "statistics_date";

  public static final String REPAIRED_NUM = "repaired_num";

  public static final String INCREASING_NUM = "increasing_num";

  public static final String APP_ID = "app_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.id;
  }

}
