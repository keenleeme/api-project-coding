package com.dbappsecurity.aas.module.resources.entity;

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
 * API合并模板表
 *
 *
 * @author zhen.li

 * @createTime 2023/07/03 09:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_api_merge_template")
public class ResApiMergeTemplate extends Model<ResApiMergeTemplate> {

  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(value = "api_merge_template_id", type = IdType.ASSIGN_ID)
  private String apiMergeTemplateId;

  /**
   * 应用主键ID
   */
  @TableField("app_id")
  private String appId;

  /**
   * API主键ID
   */
  @TableField("api_id")
  private String apiId;

  /**
   * API接口方法
   */
  @TableField("api_method")
  private String apiMethod;

  /**
   * API接口路径
   */
  @TableField("api_path")
  private String apiPath;

  /**
   * API接口路径分段信息
   */
  @TableField("api_path_segments")
  private String apiPathSegments;

  /**
   * API接口路径分段长度
   */
  @TableField("api_path_segments_length")
  private Integer apiPathSegmentsLength;

  /**
   * API接口路径分段信息模板
   */
  @TableField("api_path_segments_template")
  private String apiPathSegmentsTemplate;

  /**
   * API参数位置配置
   */
  @TableField("api_param_config")
  private String apiParamConfig;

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


  public static final String API_MERGE_TEMPLATE_ID = "api_merge_template_id";

  public static final String APP_ID = "app_id";

  public static final String API_ID = "api_id";

  public static final String API_METHOD = "api_method";

  public static final String API_PATH = "api_path";

  public static final String API_PATH_SEGMENTS = "api_path_segments";

  public static final String API_PATH_SEGMENTS_LENGTH = "api_path_segments_length";

  public static final String API_PATH_SEGMENTS_TEMPLATE = "api_path_segments_template";

  public static final String API_PARAM_CONFIG = "api_param_config";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.apiMergeTemplateId;
  }

}
