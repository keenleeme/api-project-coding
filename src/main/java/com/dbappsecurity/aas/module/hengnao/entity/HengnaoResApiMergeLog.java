package com.dbappsecurity.aas.module.hengnao.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API聚合记录表
 *
 * @author zhen.li
 * @createTime 2024/04/12 15:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_hengnao_res_api_merge_log")
public class HengnaoResApiMergeLog extends Model<HengnaoResApiMergeLog> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 恒脑API聚合记录主键ID
   */
  @TableId(value = "hengnao_res_api_merge_id", type = IdType.ASSIGN_ID)
  private String hengnaoResApiMergeId;

  /**
   * 恒脑接口调用记录ID
   */
  @TableField("hengnao_api_call_log_id")
  private String hengnaoApiCallLogId;

  /**
   * 合并到的API资源ID
   */
  @TableField("merged_to_api_id")
  private String mergedToApiId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private String apiId;

  /**
   * API名称
   */
  @TableField("api_name")
  private String apiName;

  /**
   * API接口方法
   */
  @TableField("api_method")
  private String apiMethod;

  /**
   * 恒脑聚合后的API接口路径
   */
  @TableField("aggregate_api_path")
  private String aggregateApiPath;

  /**
   * API接口路径
   */
  @TableField("api_path")
  private String apiPath;

  /**
   * 应用资源ID
   */
  @TableField("app_id")
  private String appId;

  /**
   * API生命周期：new新发现、active活跃、relive复活、offline疑似下线
   */
  @TableField("api_life_cycle")
  private String apiLifeCycle;

  /**
   * API返回类型
   */
  @TableField("api_content_type")
  private String apiContentType;

  /**
   * API部署域
   */
  @TableField("api_dest_domain")
  private String apiDestDomain;

  /**
   * API访问量
   */
  @TableField("api_visit_num")
  private Long apiVisitNum;

  /**
   * 发现时间
   */
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 最近复活时间
   */
  @TableField("last_relive_time")
  private LocalDateTime lastReliveTime;

  /**
   * 应用包含的请求数据标签列表，多个标签用逗号隔开
   */
  @TableField("req_data_tag_name")
  private String reqDataTagName;

  /**
   * 应用包含的返回数据标签列表，多个标签用逗号隔开
   */
  @TableField("rsp_data_tag_name")
  private String rspDataTagName;

  /**
   * API访问域
   */
  @TableField("api_src_domain")
  private String apiSrcDomain;

  /**
   * API去重数据量
   */
  @TableField("api_no_repeat_data_volume")
  private Long apiNoRepeatDataVolume;

  /**
   * API分类
   */
  @TableField("api_class")
  private String apiClass;

  /**
   * API类型
   */
  @TableField("api_type")
  private String apiType;

  /**
   * API接口路径分段信息：{"0:"user","1":"1234"}
   */
  @TableField("api_path_segments")
  private String apiPathSegments;

  /**
   * API参数位置配置：[{"apiParamIndex": 0, "apiParamName": "id", "apiParamExample": "123"}]
   */
  @TableField("api_param_config")
  private String apiParamConfig;

  /**
   * 是否出境(0-未出境 1-出境)
   */
  @TableField("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域(0-未出域 1-出域)
   */
  @TableField("is_depart_security_domain")
  private Integer isDepartSecurityDomain;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  @TableField("is_scanning_assets")
  private Integer isScanningAssets;

  /**
   * AI解读是否为API(0-否 1-是)
   */
  @TableField("ai_interpretation_is_api")
  private Integer aiInterpretationIsApi;

  /**
   * AI解读是否为API分析描述
   */
  @TableField("ai_interpretation_is_api_analysis")
  private String aiInterpretationIsApiAnalysis;

  /**
   * AI解读业务类型
   */
  @TableField("ai_interpretation_business_type")
  private String aiInterpretationBusinessType;

  /**
   * AI解读业务类型分析描述
   */
  @TableField("ai_interpretation_business_type_analysis")
  private String aiInterpretationBusinessTypeAnalysis;
  /**
   * AI解读业务数据
   */
  @TableField("ai_interpretation_business_data")
  private String aiInterpretationBusinessData;

  /**
   * AI解读业务敏感数据分析描述
   */
  @TableField("ai_interpretation_business_data_analysis")
  private String aiInterpretationBusinessDataAnalysis;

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


  public static final String HENGNAO_RES_API_MERGE_ID = "hengnao_res_api_merge_id";

  public static final String HENGNAO_API_CALL_LOG_ID = "hengnao_api_call_log_id";

  public static final String MERGED_TO_API_ID = "merged_to_api_id";

  public static final String API_ID = "api_id";

  public static final String API_NAME = "api_name";

  public static final String API_METHOD = "api_method";

  public static final String API_PATH = "api_path";

  public static final String APP_ID = "app_id";

  public static final String API_LIFE_CYCLE = "api_life_cycle";

  public static final String API_CONTENT_TYPE = "api_content_type";

  public static final String API_DEST_DOMAIN = "api_dest_domain";

  public static final String API_VISIT_NUM = "api_visit_num";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String LAST_RELIVE_TIME = "last_relive_time";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String API_SRC_DOMAIN = "api_src_domain";

  public static final String API_NO_REPEAT_DATA_VOLUME = "api_no_repeat_data_volume";

  public static final String API_CLASS = "api_class";

  public static final String API_TYPE = "api_type";

  public static final String API_PATH_SEGMENTS = "api_path_segments";

  public static final String API_PARAM_CONFIG = "api_param_config";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String IS_SCANNING_ASSETS = "is_scanning_assets";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.hengnaoResApiMergeId;
  }

}
