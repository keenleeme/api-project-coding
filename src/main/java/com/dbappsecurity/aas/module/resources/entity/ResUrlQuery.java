package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * URL资源分页查询条件bean对象
 *
 * @author zhen.li
 * @createTime 2024/01/17 15:58:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResUrlQuery extends SubstepQuery {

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
   * URL接口路径(前后模糊)
   */
  @LikeEscape
  private String urlPath;

  /**
   * URL请求方法(全部大写)
   */
  private String httpMethod;

  /**
   * URL资源ID(英文逗号隔开)
   */
  @CommaList
  private String urlId;

  /**
   * 应用ID(英文逗号隔开)
   */
  @CommaList
  private String appId;

  /**
   * URL名称(前后模糊)
   */
  @LikeEscape
  private String urlName;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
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
   * 返回类型(英文逗号隔开)
   */
  @CommaList
  private String urlContentType;

  /**
   * 部署域(英文逗号隔开)
   */
  @CommaList
  private String urlDestDomain;

  /**
   * 访问域(英文逗号隔开)
   */
  @CommaList
  private String urlSrcDomain;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  @TableField("is_scanning_assets")
  private Integer isScanningAssets;

  /**
   * 最后活跃时间开始时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 最后活跃时间结束时间戳（Unix毫秒）
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * AI解读是否为API(0-否 1-是)(或)
   */
  private Integer aiInterpretationIsApi;

  /**
   * AI解读业务类型
   */
  @CommaList
  private String aiInterpretationBusinessTypeOr;

  /**
   * AI解读业务数据(或)
   */
  @CommaList
  private String aiInterpretationBusinessDataOr;

  /**
   * AI解读业务数据(且)
   */
  @CommaList
  private String aiInterpretationBusinessDataAnd;

  @Valid
  @JsonUnwrapped
  private Pages<ResUrlVO> pages;

}
