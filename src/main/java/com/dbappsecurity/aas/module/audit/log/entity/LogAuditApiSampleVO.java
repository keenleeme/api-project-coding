package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.common.json.JsonArray2List;
import com.dbappsecurity.aas.common.json.JsonArray2StrList;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 审计日志API样例展示类
 *
 * @author zhen.li
 * @ClassName LogAuditApiSampleVO.java
 * @createTime 2025/8/21 10:58:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogAuditApiSampleVO extends LogAuditApiSample {

  @Serial
  private static final long serialVersionUID = 8094100970736713301L;

  /**
   * 审计日志主键ID
   */
  private String auditLogId;

  /**
   * 文件名称列表
   */
  @JsonArray2List
  @JsonProperty("fileNameList")
  private String fileNameAll;

  /**
   * 文件MD5列表
   */
  @JsonArray2List
  @JsonProperty("fileMd5List")
  private String fileMd5All;

  /**
   * 文件日志ID列表
   */
  @JsonArray2StrList
  @JsonProperty("fileIdList")
  private String fileIdAll;

  /**
   * 请求数据标签
   */
  @JsonArray2List
  @JsonProperty("reqDataTagNameList")
  private String reqDataTagNameList;

  /**
   * 返回数据标签
   */
  @JsonArray2List
  @JsonProperty("rspDataTagNameList")
  private String rspDataTagNameList;

  /**
   * 请求头全部内容
   */
  @JsonProperty("reqHeaderAll")
  private String reqHeaderAllStr;

  /**
   * 响应头全部内容
   */
  @JsonProperty("rspHeaderAll")
  private String rspHeaderAllStr;

  /**
   * 数据标签及等级
   */
  @JsonProperty("dataTagLevel")
  private String dataTagLevelStr;

  /**
   * 应用名称(根据dport和dip查询唯一应用名称)
   */
  private String appName;

  /**
   * 数据标签名称同主键ID映射
   */
  @JsonProperty("dataTagNameIdRelation")
  private String dataTagNameIdRelationStr;

}
