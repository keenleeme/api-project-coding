package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * API纠偏表
 *
 * @author stream.shen

 * @createTime 2024/04/08 20:04:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_correct_deviation_api")
public class CorrectDeviationApi extends Model<CorrectDeviationApi> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * API纠偏主键ID
   */
  @NotBlank(message = "API纠偏表主键ID不能为空", groups = {UpdateGroup.class})
  @TableId("correct_deviation_api_id")
  private String correctDeviationApiId;

  /**
   * 恒脑接口调用记录ID
   */
  @TableField("hengnao_api_call_log_id")
  private Long hengnaoApiCallLogId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private String apiId;

  /**
   * 是否为API 0 否 1 是
   */
  @TableField("is_api")
  private Integer isApi;

  /**
   * 是否为API分析描述
   */
  @TableField("is_api_analysis")
  private String isApiAnalysis;

  /**
   * 处理状态 unhandled 未处理 ignored 已忽略 handled 已处理
   */
  @TableField("handle_status")
  private HengnaoHandleStatusEnum handleStatus;

  /**
   * 状态码 0成功 非0失败
   */
  @TableField("status_code")
  private String statusCode;

  /**
   * API接口路径
   */
  @TableField(exist = false)
  private String apiPath;

  /**
   * 请求报文
   */
  @TableField(exist = false)
  private String reqBody;

  /**
   * 响应报文
   */
  @TableField(exist = false)
  private String rspBody;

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


  public static final String CORRECT_DEVIATION_API_ID = "correct_deviation_api_id";

  public static final String HENGNAO_API_CALL_LOG_ID = "hengnao_api_call_log_id";

  public static final String API_ID = "api_id";

  public static final String IS_API = "is_api";

  public static final String HANDLE_STATUS = "handle_status";

  public static final String STATUS_CODE = "status_code";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.correctDeviationApiId;
  }

}
