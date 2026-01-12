package com.dbappsecurity.aas.module.log.streaming.event;

import cn.hutool.core.text.CharSequenceUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 审计日志流事件实体
 *
 * @author spike.wang
 * @ClassName AuditLogEvent.java
 * @createTime 2022/5/13 14:57:00
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuditLogEvent extends AbstractLogEvent {

  /**
   * 审计日志ID
   */
  @JsonProperty("audit_id")
  private Long auditId;

  /**
   * 是否告警
   */
  @JsonProperty("is_alarm")
  private Integer isAlarm;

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
   * 数据标签命中详情信息
   */
  @JsonIgnore
  @Deprecated(forRemoval = true)
  private Map<String, List<String>> dataTagHitDetails;

  /**
   * 大模型类型
   */
  @JsonProperty("llm_type")
  private String llmType;

  /**
   * URL主键ID
   */
  @JsonProperty("url_id")
  private String urlId;

  /**
   * 大模型请求体
   */
  @JsonProperty("llm_req_body")
  private String llmReqBody;

  /**
   * 大模型响应体
   */
  @JsonProperty("llm_rsp_body")
  private String  llmRspBody;

  /**
   * 请求报文长度（单位字节）
   */
  @JsonProperty("llm_req_len")
  private Integer llmReqLen;

  /**
   * 响应报文长度（单位字节）
   */
  @JsonProperty("llm_rsp_len")
  private Integer llmRspLen;

  /**
   * 请求token数量
   */
  @JsonProperty("req_token_num")
  private Integer reqTokenNum;

  /**
   * 响应token数量
   */
  @JsonProperty("rsp_token_num")
  private Integer rspTokenNum;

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
   * 登录账号位置
   */
  @JsonIgnore
  private String accountPickLocation;

  /**
   * 登录凭证位置
   */
  @JsonIgnore
  private String accountTokenLocation;

  /**
   * 是否被合并过
   */
  @JsonIgnore
  private Boolean isMerged = false;

  public AuditLogEvent() {
    this.setLogType(LogTypeEnum.AUDIT);
  }

  @Override
  public void clear() {
    super.clear();
    this.auditId = null;
    this.isAlarm = null;
    this.fileIdAll = null;
    this.fileMd5All = null;
    this.fileNameAll = null;
    this.accountPickLocation = null;
    this.accountTokenLocation = null;
    this.isMerged = null;
    this.dataTagHitDetails = null;
    this.dataTagHitDetailsMd5 = null;
    this.dataTagHitDetailsRaw = null;
    this.llmType = null;
    this.llmReqBody = null;
    this.llmRspBody = null;
    this.llmReqLen = null;
    this.llmRspLen = null;
    this.reqTokenNum = null;
    this.rspTokenNum = null;
    this.urlId = null;
  }

  @Override
  public Long getId() {
    return this.getAuditId();
  }

  @Override
  public LogTypeEnum getLogType() {
    if (super.getLogType() == null) {
      this.setLogType(LogTypeEnum.AUDIT);
    }

    return super.getLogType();
  }

  @Override
  public String lookupTemplateKey(String key) {
    Object value;
    switch (key) {
      case AuditLogTag.AUDIT_ID:
        value = this.getAuditId();
        break;

      case AuditLogTag.IS_ALARM:
        value = this.getIsAlarm();
        break;

      case AuditLogTag.FILE_ID_ALL:
        value = this.getFileIdAll();
        break;

      case AuditLogTag.FILE_MD5_ALL:
        value = this.getFileMd5All();
        break;

      case AuditLogTag.FILE_NAME_ALL:
        value = this.getFileNameAll();
        break;

      case AbstractLogTag.DATA_TAG_HITS_MD5_MAX_COUNT:
        value = this.buildDataTagHitsMd5MaxCount(this.getDataTagHitDetailsMd5());
        break;

      case AuditLogTag.LLM_TYPE:
        value = this.getLlmType();
        break;

      case AuditLogTag.LLM_AUDIT_ENABLE:
        value = CharSequenceUtil.isNotBlank(this.getLlmType())?1:0;
        break;

      default:
        value = super.lookupTemplateCommonKey(key);
        break;
    }

    return safeString(value);
  }
}
