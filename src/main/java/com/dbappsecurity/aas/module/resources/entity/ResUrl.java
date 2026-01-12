package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ApiParamConfigTypeHandler;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.beans.BeanUtils;

/**
 *
 * URL资源
 *
 *
 * @author spike.wang
 * @createTime 2024/01/15 17:16:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_res_url", autoResultMap = true)
public class ResUrl extends Model<ResUrl> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * URL主键ID
   */
  @TableId(value = "url_id", type = IdType.ASSIGN_ID)
  private String urlId;

  /**
   * URL名称
   */
  @TableField("url_name")
  private String urlName;

  /**
   * URL接口方法
   */
  @TableField(value = "http_method")
  private String httpMethod;

  /**
   * URL接口路径
   */
  @TableField(value = "url_path")
  private String urlPath;

  /**
   * 应用资源ID
   */
  @TableField(value = "app_id")
  private String appId;

  /**
   * API生命周期：new新发现、active活跃、relive复活、offline疑似下线（从API移动时保留的信息）
   */
  @TableField("api_life_cycle")
  private ResLifeCycleEnum apiLifeCycle;

  /**
   * URL返回类型
   */
  @TableField("url_content_type")
  private String urlContentType;

  /**
   * URL访问域
   */
  @TableField("url_src_domain")
  private String urlSrcDomain;

  /**
   * URL部署域
   */
  @TableField("url_dest_domain")
  private String urlDestDomain;

  /**
   * URL访问量
   */
  @OrderByField
  @TableField("url_visit_num")
  private Long urlVisitNum;

  /**
   * 发现时间
   */
  @OrderByField
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @OrderByField
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 最近复活时间
   */
  @TableField("last_relive_time")
  private LocalDateTime lastReliveTime;

  /**
   * 包含的请求数据标签列表，多个标签用逗号隔开
   */
  @TableField("req_data_tag_name")
  private String reqDataTagName;

  /**
   * 包含的返回数据标签列表，多个标签用逗号隔开
   */
  @TableField("rsp_data_tag_name")
  private String rspDataTagName;

  /**
   * 源IP信息，多个IP用逗号隔开
   */
  @TableField("sip")
  private String sip;

  /**
   * 响应码信息，多个响应码用逗号隔开
   */
  @TableField("rsp_code")
  private String rspCode;


  /**
   * API去重数据量（从API移动时保留的信息）
   */
  @TableField("api_no_repeat_data_volume")
  private Long apiNoRepeatDataVolume;

  /**
   * URL类型
   */
  @TableField("url_type")
  private String urlType;

  /**
   * API接口路径分段信息：{"0:"user","1":"1234"}（从API移动时保留的信息）
   */
  @TableField(value = "api_path_segments", typeHandler = ApiPathSegmentsTypeHandler.class)
  private Map<String, String> apiPathSegments;

  /**
   * API参数位置配置：[{"apiParamIndex": 0, "apiParamName": "id", "apiParamExample": "123"}]（从API移动时保留的信息）
   */
  @TableField(value = "api_param_config", typeHandler = ApiParamConfigTypeHandler.class)
  private List<ApiParamConfig> apiParamConfig;

  /**
   * 是否出境(0-未出境 1-出境)（从API移动时保留的信息）
   */
  @TableField("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域(0-未出域 1-出域)（从API移动时保留的信息）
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
   * AI解读业务数据分析描述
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


  public static final String URL_ID = "url_id";

  public static final String URL_NAME = "url_name";

  public static final String HTTP_METHOD = "http_method";

  public static final String URL_PATH = "url_path";

  public static final String APP_ID = "app_id";

  public static final String API_LIFE_CYCLE = "api_life_cycle";

  public static final String URL_CONTENT_TYPE = "url_content_type";

  public static final String URL_SRC_DOMAIN = "url_src_domain";

  public static final String URL_DEST_DOMAIN = "url_dest_domain";

  public static final String URL_VISIT_NUM = "url_visit_num";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String LAST_RELIVE_TIME = "last_relive_time";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String API_NO_REPEAT_DATA_VOLUME = "api_no_repeat_data_volume";

  public static final String URL_TYPE = "url_type";

  public static final String API_PATH_SEGMENTS = "api_path_segments";

  public static final String API_PARAM_CONFIG = "api_param_config";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.urlId;
  }

  public static ResUrl buildResUrl(ResApi resApi) {
    ResUrl resUrl = new ResUrl();
    BeanUtils.copyProperties(resApi, resUrl);
    resUrl.setUrlName(resApi.getApiName())
        .setUrlPath(resApi.getApiPath())
        .setHttpMethod(resApi.getApiMethod())
        .setUrlContentType(resApi.getApiContentType())
        .setUrlSrcDomain(resApi.getApiSrcDomain())
        .setUrlDestDomain(resApi.getApiDestDomain())
        .setUrlVisitNum(resApi.getApiVisitNum())
        .setUrlType(resApi.getApiType())
        .setUrlId(resApi.getApiId())
        .setIsScanningAssets(resApi.getIsScanningAssets());
    return resUrl;
  }

}
