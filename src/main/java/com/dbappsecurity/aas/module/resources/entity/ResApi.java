package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoResApiMergeLog;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoResApiMergeLogMapper;
import com.dbappsecurity.aas.module.resources.collect.api.ApiHashBuilder;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ApiParamConfigTypeHandler;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeLogMapper;
import com.dbappsecurity.aas.module.resources.service.ResLifeCycleConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.openhft.hashing.LongHashFunction;
import org.springframework.beans.BeanUtils;

/**
 * API资源
 *
 * @author spike.wang
 * @createTime 2022/06/29 19:57:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName(value = "t_res_api", autoResultMap = true)
public class ResApi extends Model<ResApi> {

  private static final long serialVersionUID = 1L;

  /**
   * xx3哈希函数实例。此处缓存是为了保持种子统一（默认种子0）
   */
  public static final LongHashFunction HASH_FUNCTION = LongHashFunction.xx3();

  /**
   * API主键ID
   */
  @TableId(value = "api_id", type = IdType.ASSIGN_ID)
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
   * 发现时间
   */
  @OrderByField(orderSql = "t1.discover_time")
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @OrderByField(orderSql = "t1.last_active_time")
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 最近复活时间
   */
  @TableField("last_relive_time")
  private LocalDateTime lastReliveTime;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @TableField(value = "req_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @TableField(value = "rsp_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String rspDataTagName;

  /**
   * 生命周期：新发现/new、活跃/active、复活/relive、疑似下线/offline
   */
  @ExcelProperty(converter = ResLifeCycleConverter.class)
  @TableField(value = "api_life_cycle")
  private ResLifeCycleEnum apiLifeCycle;

  /**
   * api返回类型
   */
  @TableField(value = "api_content_type")
  private String apiContentType;

  /**
   * api访问量
   */
  @OrderByField
  @TableField(value = "api_visit_num")
  private Long apiVisitNum;

  /**
   * API资源对应脆弱性风险数量
   */
  @OrderByField
  @TableField(value = "api_risk_fragility_count")
  private Long apiRiskFragilityCount;

  /**
   * api部署域
   */
  @TableField(value = "api_dest_domain")
  private String apiDestDomain;

  /**
   * api访问域
   */
  @TableField(value = "api_src_domain")
  private String apiSrcDomain;

  /**
   * api去重数据量
   */
  @TableField(value = "api_no_repeat_data_volume")
  private Long apiNoRepeatDataVolume;

  /**
   * API分类
   */
  @TableField(value = "api_class")
  private ApiClassEnum apiClass;

  /**
   * API类型
   */
  @TableField(value = "api_type", updateStrategy = FieldStrategy.NOT_NULL)
  private String apiType;

  /**
   * API接口路径分段信息
   */
  @TableField(value = "api_path_segments", typeHandler = ApiPathSegmentsTypeHandler.class)
  private Map<String, String> apiPathSegments;

  /**
   * API参数位置配置
   */
  @TableField(value = "api_param_config", typeHandler = ApiParamConfigTypeHandler.class)
  private List<ApiParamConfig> apiParamConfig;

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
   * API参数信息掩码
   */
  @TableField("api_segments_mask")
  private Long apiSegmentsMask;

  /**
   * API哈希值
   */
  @TableField("api_hash")
  private Long apiHash;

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

  @JsonIgnore
  @Getter(AccessLevel.NONE)
  @TableField(exist = false)
  private final AtomicBoolean processed = new AtomicBoolean(false);

  public static final String API_ID = "api_id";

  public static final String API_NAME = "api_name";

  public static final String API_METHOD = "api_method";

  public static final String API_PATH = "api_path";

  public static final String APP_ID = "app_id";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String API_LIFE_CYCLE = "api_life_cycle";

  public static final String API_CONTENT_TYPE = "api_content_type";

  public static final String API_VISIT_NUM = "api_visit_num";

  public static final String API_RISK_FRAGILITY_COUNT = "api_risk_fragility_count";

  public static final String API_DEST_DOMAIN = "api_dest_domain";

  public static final String API_SRC_DOMAIN = "api_src_domain";

  public static final String API_NO_REPEAT_DATA_VOLUME = "api_no_repeat_data_volume";

  public static final String API_TYPE = "api_type";

  public static final String API_PATH_SEGMENTS = "api_path_segments";

  public static final String API_PARAM_CONFIG = "api_param_config";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String API_CLASS = "api_class";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.apiId;
  }

  public boolean markProcessed() {
    return this.processed.compareAndSet(false, true);
  }

  public void resetProcessState() {
    this.processed.set(false);
  }

  public void clear(){
    this.apiId = null;
    this.apiName = null;
    this.apiMethod = null;
    this.apiPath = null;
    this.appId = null;
    this.discoverTime = null;
    this.lastActiveTime = null;
    this.lastReliveTime = null;
    this.reqDataTagName = null;
    this.rspDataTagName = null;
    this.apiLifeCycle = null;
    this.apiContentType = null;
    this.apiVisitNum = null;
    this.apiDestDomain = null;
    this.apiSrcDomain = null;
    this.apiNoRepeatDataVolume=  null;
    this.apiClass = null;
    this.apiType = null;
    this.apiPathSegments = null;
    this.apiParamConfig = null;
    this.isDepartFrontier = null;
    this.isDepartSecurityDomain = null;
    this.isScanningAssets = null;
    this.createTime = null;
    this.updateTime = null;
    this.deleted = null;
  }

  public boolean processed() {
    return this.processed.get();
  }

  public static List<String> getApiIds(String apiId) {
    Set<String> apiIdSet = new HashSet<>();
    // 从t_res_api_merge_log表中查询出历史上被合并的API资源
    ResApiMergeLogMapper resApiMergeLogMapper = SpringUtil.getBean(ResApiMergeLogMapper.class);
    List<String> mergedApiIdList = resApiMergeLogMapper.findMergedApiIdList(apiId);
    if (CollUtil.isNotEmpty(mergedApiIdList)) {
      apiIdSet.addAll(mergedApiIdList);
    }
    // 从t_hengnao_res_api_merge_log表中查询出历史上被合并的API资源
    HengnaoResApiMergeLogMapper hengnaoResApiMergeLogMapper = SpringUtil.getBean(HengnaoResApiMergeLogMapper.class);
    List<String> hengnaoMergedApiIdList = new LambdaQueryChainWrapper<>(hengnaoResApiMergeLogMapper)
        .eq(HengnaoResApiMergeLog::getMergedToApiId, apiId)
        .select(HengnaoResApiMergeLog::getApiId)
        .list().stream().map(HengnaoResApiMergeLog::getApiId)
        .toList();
    if (CollUtil.isNotEmpty(hengnaoMergedApiIdList)) {
      apiIdSet.addAll(hengnaoMergedApiIdList);
    }
    apiIdSet.add(apiId);
    return CollUtil.newArrayList(apiIdSet);
  }

  public static ResApi buildResApi(ResUrl resUrl) {
    ResApi resApi = new ResApi();
    BeanUtils.copyProperties(resUrl, resApi);
    resApi.setApiName(resUrl.getUrlName())
        .setApiPath(resUrl.getUrlPath())
        .setApiMethod(resUrl.getHttpMethod())
        .setApiContentType(resUrl.getUrlContentType())
        .setApiSrcDomain(resUrl.getUrlSrcDomain())
        .setApiDestDomain(resUrl.getUrlDestDomain())
        .setApiVisitNum(resUrl.getUrlVisitNum())
        .setApiType(resUrl.getUrlType())
        .setApiId(resUrl.getUrlId())
        .setIsScanningAssets(resUrl.getIsScanningAssets());
    return resApi;
  }


  /**
   * 更新当前对象的API掩码和哈希值
   *
   * @author spike.wang
   * @date 2025/10/29 14:07
   */
  public ResApi updateApiMaskAndHash() {
    long mask;
    if (CollUtil.isEmpty(this.apiParamConfig)) {
      // 没有参数，无需计算掩码
      mask = -1L;
    } else {
      // 构建出的掩码二进制中，有apiPathSegments.size()个1
      mask = (1L << this.apiPathSegments.size()) - 1;
      for (ApiParamConfig paramConfig : this.apiParamConfig) {
        Integer apiParamIndex = paramConfig.getApiParamIndex();
        // 将apiParamIndex对应的位设为0，表示该位置是参数
        mask &= ~(1L << apiParamIndex);
      }
    }

    // ApiHashBuilder不再缓存，一般用到此方法的情况都是要入库，此时创建的对象很多，不差这一个对象了
    ApiHashBuilder apiHashBuilder = new ApiHashBuilder();
    apiHashBuilder.putString(this.appId)
        .putString(this.apiMethod);

    if (CollUtil.isEmpty(this.apiParamConfig)) {
      // 没有参数，不拼接掩码位
      apiHashBuilder.putString(this.apiPath);
    } else {
      apiHashBuilder.putString(String.valueOf(this.apiPathSegments.size()))
          .putString(String.valueOf(mask));
      for (int i = 0; i < this.apiPathSegments.size(); i++) {
        boolean thisPartIsParam = ((mask >> i) & 1) == 0;
        if (!thisPartIsParam) {
          String part = this.apiPathSegments.get(String.valueOf(i));
          apiHashBuilder.putSlash()
              .putString(part);
        }
      }
    }

    this.apiSegmentsMask = mask;
    this.apiHash = apiHashBuilder.getHash();

    return this;
  }

}
