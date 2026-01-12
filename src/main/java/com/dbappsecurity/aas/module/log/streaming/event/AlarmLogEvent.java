package com.dbappsecurity.aas.module.log.streaming.event;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog.AlarmLevelEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.*;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

/**
 * 告警日志流事件实体
 *
 * @author spike.wang
 * @ClassName AlarmLogEvent.java
 * @createTime 2022/5/13 14:58:00
 */

@Slf4j
@Data
@EqualsAndHashCode(callSuper = true)
public class AlarmLogEvent extends AbstractLogEvent {

  /**
   * 告警日志ID
   */
  @JsonProperty("alarm_id")
  private Long alarmId;

  /**
   * 风险ID
   */
  @JsonProperty("risk_id")
  private Long riskId;

  /**
   * 审计日志ID列表
   */
  @JsonProperty("audit_id_all")
  private List<Long> auditIdAll;

  /**
   * 告警等级
   */
  @JsonProperty("alarm_level")
  private Integer alarmLevel;

  /**
   * 告警名称
   */
  @JsonProperty("alarm_name")
  private String alarmName;

  /**
   * 策略ID
   */
  @JsonProperty("policy_id")
  private String policyId;

  /**
   * 风险策略类型：脆弱性风险策略fragility 行为风险策略behavior
   */
  @JsonProperty("policy_class")
  private PolicyClassEnum policyClass;

  /**
   * 数据标签命中详情信息 MD5
   */
  @JsonProperty("data_tag_hit_details_md5")
  private Map<String, List<String>> dataTagHitDetailsMd5;
  /**
   * 数据标签命中详情信息 raw
   */
  @JsonProperty("data_tag_hit_details_raw")
  private Map<String, List<String>> dataTagHitDetailsRaw;

  /**
   * 行为主体信息
   */
  @JsonIgnore
  private JSONObject riskBehaviorBodyInfo;

  @JsonIgnore
  private String riskBehaviorBodyInfoStr;

  /**
   * AI判断已排除，默认为false
   */
  @JsonIgnore
  private Boolean aiInterpretationExcluded = false;

  /**
   * 行为主体类别
   */
  @JsonProperty("risk_behavior_body_class")
  private RiskBehaviorBodyClassEnum riskBehaviorBodyClass;

  /**
   * 深拷贝方法
   */
  public AlarmLogEvent copy() {
    AlarmLogEvent newEvent = new AlarmLogEvent();
    // 拷贝父类及自身的基本字段
    BeanUtils.copyProperties(this, newEvent);

    // 深拷贝集合字段
    if (this.auditIdAll != null) {
      newEvent.setAuditIdAll(new ArrayList<>(this.auditIdAll));
    }
    if (this.dataTagHitDetailsMd5 != null) {
      Map<String, List<String>> newMap = new HashMap<>();
      this.dataTagHitDetailsMd5.forEach((k, v) -> newMap.put(k, v != null ? new ArrayList<>(v) : null));
      newEvent.setDataTagHitDetailsMd5(newMap);
    }
    if (this.dataTagHitDetailsRaw != null) {
      Map<String, List<String>> newMap = new HashMap<>();
      this.dataTagHitDetailsRaw.forEach((k, v) -> newMap.put(k, v != null ? new ArrayList<>(v) : null));
      newEvent.setDataTagHitDetailsRaw(newMap);
    }
    if (this.riskBehaviorBodyInfo != null) {
      newEvent.setRiskBehaviorBodyInfo((JSONObject) this.riskBehaviorBodyInfo.clone());
    }

    return newEvent;
  }

  /**
   * 文件上传数量
   */
  @JsonProperty("file_upload_num")
  private Long fileUploadNum;

  /**
   * 文件下载数量
   */
  @JsonProperty("file_download_num")
  private Long fileDownloadNum;

  /**
   * 所有文件日志ID
   */
  @JsonProperty("file_id_all")
  private List<Long> fileIdAll;

  /**
   * 所有文件MD5
   */
  @JsonProperty("file_md5_all")
  private List<String> fileMd5All;

  /**
   * 所有文件MD5
   */
  @JsonProperty("file_name_all")
  private List<String> fileNameAll;

  /**
   * 检测到产生告警的文本内容
   */
  @JsonProperty("match_text")
  private String matchText;

  public AlarmLogEvent() {
    //防止logType字段不存在，先设置一下值
    this.setLogType(LogTypeEnum.ALARM);
  }

  @Override
  public void clear() {
    super.clear();
    this.alarmId = null;
    this.riskId = null;
    this.auditIdAll = null;
    this.alarmLevel = null;
    this.alarmName = null;
    this.policyId = null;
    this.policyClass = null;
    this.dataTagHitDetailsMd5 = null;
    this.dataTagHitDetailsRaw = null;
    this.riskBehaviorBodyInfo = null;
    this.riskBehaviorBodyClass = null;
    this.fileUploadNum = null;
    this.fileDownloadNum = null;
    this.fileIdAll = null;
    this.fileMd5All = null;
    this.fileNameAll = null;
    this.matchText = null;
  }

  @Override
  public Long getId() {
    return this.alarmId;
  }


  @Override
  public LogTypeEnum getLogType() {
    if (super.getLogType() == null) {
      this.setLogType(LogTypeEnum.ALARM);
    }

    return super.getLogType();
  }

  /**
   * TODO:V5.R03C00 告警事件对象有变动 涉及到Aidsc告警推送
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/1/3 15:41
   */
  @Override
  public String lookupTemplateKey(String key) {
    Object value;
    switch (key) {
      case AlarmLogTag.ALARM_ID:
        value = this.getAlarmId();
        break;

      case AlarmLogTag.AUDIT_ID_ALL:
        value = this.getAuditIdAll();
        break;

      case AlarmLogTag.ALARM_LEVEL:
        value = this.getAlarmLevel();
        break;

      case AlarmLogTag.ALARM_LEVEL_NAME:
        value = AlarmLevelEnum.getDesc(this.getAlarmLevel());
        break;

      case AlarmLogTag.ALARM_NAME:
        value = this.getAlarmName();
        break;

      case AlarmLogTag.FILE_ID_ALL:
        value = this.getFileIdAll();
        break;

      case AlarmLogTag.FILE_MD5_ALL:
        value = this.getFileMd5All();
        break;

      case AlarmLogTag.FILE_NAME_ALL:
        value = this.getFileNameAll();
        break;

      case AlarmLogTag.MATCH_TEXT:
        value = this.getMatchText();
        break;

      case AbstractLogTag.DATA_TAG_HITS_MD5_MAX_COUNT:
        value = this.buildDataTagHitsMd5MaxCount(this.getDataTagHitDetailsMd5());
        break;

      default:
        value = super.lookupTemplateCommonKey(key);
        break;
    }

    return safeString(value);
  }
}
