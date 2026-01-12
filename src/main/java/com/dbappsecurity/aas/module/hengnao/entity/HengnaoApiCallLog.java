package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.hengnao.anntation.HengnaoApiDescStr;
import com.dbappsecurity.aas.module.hengnao.entity.convert.HengnaoApiDescStrSerializeConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑接口调用记录表
 *
 * @author zhen.li
 * @createTime 2024/04/02 14:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_hengnao_api_call_log")
public class HengnaoApiCallLog extends Model<HengnaoApiCallLog> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 恒脑接口调用记录主键ID
   */
  @TableId(value = "hengnao_api_call_log_id", type = IdType.ASSIGN_ID)
  private String hengnaoApiCallLogId;

  /**
   * 恒脑接口地址
   */
  @JsonIgnore
  @TableField("hengnao_api_path")
  private String hengnaoApiPath;

  /**
   * 恒脑接口描述
   */
  @HengnaoApiDescStr
  @JsonSerialize(converter = HengnaoApiDescStrSerializeConverter.class)
  @TableField("hengnao_api_desc")
  private String hengnaoApiDesc;

  /**
   * 请求报文
   */
  @TableField("req_body")
  private String reqBody;

  /**
   * 响应报文
   */
  @TableField("rsp_body")
  private String rspBody;

  /**
   * 请求开始时间
   */
  @TableField("req_start_time")
  private LocalDateTime reqStartTime;

  /**
   * 响应结束时间
   */
  @TableField("rsp_end_time")
  private LocalDateTime rspEndTime;

  /**
   * 响应耗时
   */
  @OrderByField
  @TableField("cost_time")
  private Long costTime;

  /**
   * 响应码
   */
  @TableField("rsp_code")
  private String rspCode;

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


  public static final String HENGNAO_API_CALL_LOG_ID = "hengnao_api_call_log_id";

  public static final String HENGNAO_API_PATH = "hengnao_api_path";

  public static final String REQ_BODY = "req_body";

  public static final String RSP_BODY = "rsp_body";

  public static final String REQ_START_TIME = "req_start_time";

  public static final String RSP_END_TIME = "rsp_end_time";

  public static final String COST_TIME = "cost_time";

  public static final String RSP_CODE = "rsp_code";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.hengnaoApiCallLogId;
  }

}
