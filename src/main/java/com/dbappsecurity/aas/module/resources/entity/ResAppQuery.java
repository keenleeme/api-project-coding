package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用资源分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppQuery extends SubstepQuery {

  /**
   * 查询活跃开始时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 查询活跃结束时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime discoverStartTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   */
  private LocalDateTime discoverEndTime;

  /**
   * 应用名称(前后模糊查询，英文逗号隔开)
   */
  @LikeEscape
  private String appName;

  /**
   * 应用主类别
   */
  @CommaList
  private String appMainClass;

  /**
   * 应用子类别
   */
  @CommaList
  private String appSubClass;

  /**
   * 应用IP(前后模糊查询)
   */
  @LikeEscape
  private String appIp;

  /**
   * 应用端口(前后模糊查询)
   */
  @LikeEscape
  private String appPort;

  /**
   * 应用资源ID(精准查询，英文逗号隔开)
   */
  @CommaList
  private String appId;

  @Valid
  @JsonUnwrapped
  private Pages pages;

  /**
   * 请求数据标签名称
   */
  @CommaList
  private String reqDataTagName;

  /**
   * 返回数据标签名称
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
   * 应用状态(精准查询，英文逗号隔开)
   */
  @CommaList
  private String appStatus;

  /**
   * 应用生命周期状态(精准查询，英文逗号隔开)
   */
  @CommaList
  private String appLifeCycle;

  /**
   * 应用部署域 对应IP组的主键ID(精准查询，英文逗号隔开)
   */
  @CommaList
  private String appDestDomain;

  /**
   * 应用访问域 对应IP组的主键ID(精准查询，英文逗号隔开)
   */
  @CommaList
  private String appSrcDomain;

  /**
   * 应用协议(精准查询，英文逗号隔开)
   */
  @CommaList
  private String protoApp;

  /**
   * 应用域名(模糊查询，英文逗号隔开)
   */
  @LikeEscape
  private String appDomain;

  /**
   * 关联api数量大于等于
   */
  private String resApiCountGe;

  /**
   * 关联api数量小于等于
   */
  private String resApiCountLe;
  /**
   * app访问量大于等于
   */
  private String appVisitNumGe;

  /**
   * app访问量小于等于
   */
  private String appVisitNumLe;

  /**
   * 列表导出标识，默认 false
   */
  private Boolean exportFlag = false;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  private Integer isScanningAssets;

  /**
   * 大模型类型(精准查询，英文逗号隔开)
   */
  @CommaList
  private String llmType;

  @Data
  public static class IpRangeQuery{
    private Set<String> ipEqSet;
    private  Set<IpBetween> ipBetweenSet;
    private Set<String> ipSubNetMaskSet;
    @Data
    @AllArgsConstructor
    public static class IpBetween{
      private String startIp;
      private String endIp;
    }
  }

  /**
   * 应用IP表达式
   * 单个IP：10.149.223.101
   * IP范围：10.149.220.1-10.149.223.255
   * 通配符匹配：10.149.223.*
   * 子网掩码：10.149.223.1/24
   */
  private String appIpExp;

  /**
   * 应用ID(根据IP查询)
   */
  private String appIdByIp;

  /**
   * 应用URL前缀
   */
  private String urlPrefix;

}
