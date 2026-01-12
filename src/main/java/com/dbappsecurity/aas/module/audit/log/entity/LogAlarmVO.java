package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.common.json.JsonArray2List;
import com.dbappsecurity.aas.common.json.JsonArray2StrList;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 告警日志前端视图类
 *
 * @author stream.shen
 * @ClassName LogAlarmVO.java
 * @createTime 2022/5/5 14:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogAlarmVO extends AlarmLog {

  /**
   * 告警日志主键ID
   */
  @JsonProperty("alarmLogId")
  private String alarmId;

  /**
   * 告警日志主键ID集合
   */
  @JsonArray2StrList
  @JsonProperty("auditIdList")
  private String auditIdAll;

  /**
   * 规则ID集合(英文逗号隔开)
   */
  @JsonArray2StrList
  @JsonProperty("ruleIdList")
  private String ruleIdAll;

  /**
   * 规则名称(英文逗号隔开)
   */
  @JsonArray2List
  @JsonProperty("ruleNameList")
  private String ruleNameAll;

  /**
   * 文件名称列表
   */
  @JsonArray2List
  @JsonProperty("fileNameList")
  private String fileNameAll;

  /**
   * 文件日志ID列表
   */
  @JsonArray2StrList
  @JsonProperty("fileIdList")
  private String fileIdAll;

  /**
   * 文件MD5列表
   */
  @JsonArray2List
  @JsonProperty("fileMd5List")
  private String fileMd5All;

  /**
   * 检测到产生告警的文本内容
   */
  @JsonProperty("alarmMatchText")
  private String matchText;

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
   * 数据标签名称同主键ID映射
   */
  @JsonProperty("dataTagNameIdRelation")
  private String dataTagNameIdRelationStr;

  /**
   * 应用名称(根据dport和dip查询唯一应用名称)
   */
  private String appName;

  /**
   * 应用域名
   */
  private String appDomain;

  @JsonProperty("alarmExt1")
  private String ext1;

  @JsonProperty("alarmExt2")
  private String ext2;

  @JsonProperty("alarmExt3")
  private String ext3;

  @JsonProperty("alarmExt4")
  private String ext4;

  @JsonProperty("alarmExt5")
  private String ext5;

  @JsonProperty("alarmExt6")
  private String ext6;

  @JsonProperty("alarmExt7")
  private String ext7;

}
