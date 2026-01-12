package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.common.json.JsonArray2List;
import com.dbappsecurity.aas.common.json.JsonArray2StrList;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 审计日志前端视图类
 *
 * @author stream.shen
 * @ClassName LogAuditVO.java
 * @createTime 2022/4/28 11:10:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogAuditVO extends AuditLog {

  /**
   * 审计日志主键ID
   */
  @JsonProperty("auditLogId")
  private String auditId;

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
  private String reqDataTagNameAll;

  /**
   * 返回数据标签
   */
  @JsonArray2List
  @JsonProperty("rspDataTagNameList")
  private String rspDataTagNameAll;

  /**
   * 应用名称(根据dport和dip查询唯一应用名称)
   */
  private String appName;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 数据标签名称同主键ID映射
   */
  @JsonProperty("dataTagNameIdRelation")
  private String dataTagNameIdRelationStr;

  /**
   * 是否开启大模型审计
   */
  private YesNoEnum llmAuditEnable;

  /**
   * 分组统计数量
   */
  @JsonIgnore
  private Long count;

  @JsonProperty("auditExt1")
  private String ext1;

  @JsonProperty("auditExt2")
  private String ext2;

  @JsonProperty("auditExt3")
  private String ext3;

  @JsonProperty("auditExt4")
  private String ext4;

  @JsonProperty("auditExt5")
  private String ext5;

  @JsonProperty("auditExt6")
  private String ext6;

  @JsonProperty("auditExt7")
  private String ext7;

}
