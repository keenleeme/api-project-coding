package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.BehaviorQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogFieldValuesQuery.LogFieldValuesGroup;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiPath2SegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.AppIds2QueryConditionConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.AuditLogFileNameEscapeConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.RiskBehaviorId2BehaviorQueryConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.UrlIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.risk.behavior.entity.IpDictId2Query;
import com.dbappsecurity.aas.module.risk.behavior.entity.IpDictQuery;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.groups.Default;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.data.util.Pair;

/**
 * 审计日志查询实体类
 *
 * @author stream.shen
 * @ClassName LogAuditQuery.java
 * @createTime 2022/4/28 9:43:00
 */
@Data
@Accessors(chain = true)
public class LogAuditDistributionQuery extends UserAuthAssetQuery {

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围开始时间戳(startTime)不能为空或null",groups = {Default.class,LogFieldValuesGroup.class})
  private String startTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围结束时间戳(endTime)不能为空或null",groups = {Default.class,LogFieldValuesGroup.class})
  private String endTime;

  /**
   * 应用协议集合(英文逗号隔开)
   */
  @CommaList
  private String protoApp;

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用查询条件
   */
  @JsonIgnore
  private List<AppIpPortQueryCondition> appIpPorts;

  /**
   * 目的IP集合(英文逗号隔开)
   */
  private String dip;

  /**
   * 来源IP集合(英文逗号隔开)
   */
  private String sip;

  /**
   * 来源IP(精确查询)
   */
  private String sipEq;

  /**
   * 文件名称
   */
  @JsonDeserialize(converter = AuditLogFileNameEscapeConverter.class)
  private String fileName;

  /**
   * 文件Md5
   */
  private String fileMd5;

  /**
   * HTTP请求URL集合
   */
  private String httpUrl;

  /**
   * HTTP请求方法集合(英文逗号隔开)
   */
  @CommaList
  private String httpMethod;

  /**
   * 请求关键字集合
   */
  private String reqKeyword;

  /**
   * 响应关键字
   */
  private String rspKeyword;

  /**
   * 请求头
   */
  private String reqHeader;

  /**
   * 请求行
   */
  private String reqLine;

  /**
   * 请求体
   */
  private String reqBody;

  /**
   * 响应头
   */
  private String rspHeader;

  /**
   * 响应行
   */
  private String rspLine;

  /**
   * 响应体
   */
  private String rspBody;

  /**
   * API/URL路径
   */
  @JsonProperty("apiPath")
  @JsonDeserialize(converter = ApiPath2SegmentsConverter.class)
  private ApiPathQueryCondition apiPathCondition;

  /**
   * 会话Id(英文逗号隔开)
   */
  @CommaList
  private String sessionId;

  /**
   * 审计Id(英文逗号隔开)
   */
  private String auditLogId;

  @JsonIgnore
  private Pair<Long,Long> auditLogIdPair;

  /**
   * API主键(英文逗号隔开) 将转换为数据库查询用的API路径分片条件
   */
  @JsonProperty("apiId")
  @JsonDeserialize(converter = ApiIds2PathSegmentsConverter.class)
  private List<ApiPathQueryCondition> apiPathQueryConditionList;

  /**
   * URL主键(英文逗号隔开) 将转换为数据库查询用的API路径分片条件
   */
  @JsonProperty("urlId")
  @JsonDeserialize(converter = UrlIds2PathSegmentsConverter.class)
  private List<ApiPathQueryCondition> urlPathQueryConditionList;

  /**
   * 登陆账号
   */
  private String loginUser;

  /**
   * 登陆账号(精确查询)
   */
  private String loginUserEq;

  /**
   * 请求域名(英文逗号隔开)
   */
  private String reqDomain;

  /**
   * 响应内容是否成功
   * 默认1，成功1，失败0
   */
  @CommaList
  private String rspSuccess;

  /**
   * 请求数据标签英文逗号隔开)
   */
  @CommaList
  private String reqDataTagName;

  /**
   * 返回数据标签英文逗号隔开)
   */
  @CommaList
  private String rspDataTagName;
  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagNameAnd;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @CommaList
  private String rspDataTagNameAnd;
  /**
   * 是否查询未知登录账号
   *
   * 0 否 1 是
   */
  private YesNoEnum isUnknownLoginUser;

  /**
   * 行为风险对应的审计日志查询条件
   */
  @JsonProperty("riskBehaviorId")
  @JsonDeserialize(converter = RiskBehaviorId2BehaviorQueryConverter.class)
  private BehaviorQueryCondition behaviorQueryCondition;

  /**
   * 应用查询条件
   */
  List<AppIpPortQueryCondition> appIdQueryConditionList;
  /**
   * 是否是API审计 0 否 1 是
   */
  private Integer isApiAudit;

  /**
   * 网段查询条件
   */
  @IpDictId2Query
  @JsonProperty("ipDictId")
  private IpDictQuery ipDictQuery ;

  /**
   * 客户端IP，允许使用通配符*和网段范围、子网掩码格式，支持联想
   */
  @Ip2Query
  private IpDictQuery sipQuery;

  /**
   * 服务端IP，允许使用通配符*和网段范围、子网掩码格式，支持联想
   */
  @Ip2Query
  private IpDictQuery dipQuery;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用状态
   */
  @CommaList
  private String appStatus;

  /**
   * 访问UA
   */
  private String userAgent;

  /**
   * 是否开启大模型审计
   */
  private YesNoEnum llmAuditEnable;

  public void setAuditLogId(String auditLogId){
    Supplier<Stream<String>> streamSupplier = ()-> CharSequenceUtil.split(auditLogId, StringPool.COMMA,0,true,true).stream()
        .filter(CharSequenceUtil::isNotBlank);
    this.auditLogId = streamSupplier.get().collect(Collectors.joining(StringPool.COMMA));
    if(CharSequenceUtil.isNotBlank(this.auditLogId)){
      Long max = streamSupplier.get().mapToLong(Long::parseLong).max().orElse(0L);
      Long min = streamSupplier.get().mapToLong(Long::parseLong).min().orElse(0L);
      this.auditLogIdPair = Pair.of(min,max);
    }
  }

  /**
   * 设置应用IP
   *
   * @param dip 应用IP集合(英文逗号隔开)
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/7 20:52
   */
  public void setDip(String dip) {
    if (CharSequenceUtil.isNotBlank(this.dip) && CharSequenceUtil.isNotBlank(dip)) {
      this.dip += StrPool.COMMA + dip;
    } else {
      this.dip = dip;
    }
  }

  public void setStartTime(String startTime) {
    if (CharSequenceUtil.isNotBlank(startTime) && NumberUtils.isCreatable(startTime)) {
      this.startTime = String.valueOf(Long.parseLong(startTime) * 1000L);
    }
  }

  public void setEndTime(String endTime) {
    if (CharSequenceUtil.isNotBlank(endTime) && NumberUtils.isCreatable(endTime)) {
      this.endTime = String.valueOf(Long.parseLong(endTime) * 1000L+999L);
    }
  }

  public void setAppId(String appId) {
    this.appId = appId;
    this.appIpPorts = AppIds2QueryConditionConverter.getInstance().convert(appId);
  }

}
