package com.dbappsecurity.aas.module.aidsc.delivery;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogTag;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;

/**
 * Aidsc告警日志事件对象类
 *
 * @author stream.shen
 * @ClassName AlarmLogEvent4Aidsc.java
 * @createTime 2024/7/5 10:54:00
 */
public class AlarmLogEvent4Aidsc extends LogEvent4Aidsc<AlarmLogEvent> {

  private final LazyFunLoader<PolicyFragilityService> policyFragilityServiceLazyFunLoader
      = LazyFunLoader.on(() -> SpringUtil.getBean("policyFragilityService",PolicyFragilityService.class));

  public AlarmLogEvent4Aidsc(AlarmLogEvent logEvent) {
    super(logEvent);
  }

  @Override
  public String lookupTemplateKey(String key) {
    Object value = switch (key) {
      case AlarmLogTag.FILE_ID_ALL -> this.getFileIdAll();
      case AlarmLogTag.FILE_MD5_ALL -> this.getFileMd5All();
      case AlarmLogTag.FILE_NAME_ALL -> this.getFileNameAll();
      case AlarmLogTag.AUDIT_ID_ALL -> this.getAuditIdAll();
      case AlarmLogTag.MATCH_TEXT -> this.getMatchText();
      case THREAT_SEVERITY -> this.getThreatSeverity();
      case DIRECTION -> this.getDirection();
      case AlarmLogTag.REQ_URL -> this.getReqUrl();
      case REQ_URL_QUERY -> this.getReqUrlQuery();
      case SUGGESTION -> this.getSuggestion();
      default -> super.lookupTemplateCommonKey(key);
    };
    return AbstractLogEvent.safeString(value);
  }

  private String getFileIdAll(){
    return this.quote(this.getLogEvent().getFileIdAll());
  }

  private String getFileMd5All() {
    return this.quote(this.getLogEvent().getFileMd5All());
  }

  private String getFileNameAll() {
    return this.quote(this.getLogEvent().getFileNameAll());
  }

  private String getAuditIdAll(){
    return CollectionUtil.join(this.getLogEvent().getAuditIdAll(),StringPool.COMMA);
  }

  private String getMatchText(){
    return this.quote(this.getLogEvent().getMatchText());
  }

  private String getThreatSeverity(){
    //处理alarm_level字段 需要转换为枚举值 Medium、Low、High，原始数据为1-低风险 2-中风险 3-高风险
    String threatSeverityStr = StringPool.EMPTY;
    int alarmLevelLong = this.getLogEvent().getAlarmLevel();
    if (alarmLevelLong == 1L) {
      threatSeverityStr = "Low";
    } else if (alarmLevelLong == 2L) {
      threatSeverityStr = "Medium";
    } else if (alarmLevelLong == 3L) {
      threatSeverityStr = "High";
    }
    return threatSeverityStr;
  }

  private String getDirection(){
    //is_sip_abroad和is_dip_abroad两个字段直接拼接
    return this.getLogEvent().getIsSipAbroad().toString() + this.getLogEvent().getIsDipAbroad().toString();
  }

  private String getReqUrl() {
    return CharSequenceUtil.sub(this.quote(
            CharSequenceUtil.subBefore(this.getLogEvent().getReqUrl(),
                StringPool.QUESTION_MARK,false)),
        0,5000);
  }

  private String getReqUrlQuery(){
    return CharSequenceUtil.sub(this.quote(this.getLogEvent().getReqUrl()),
        0,5000);
  }

  private String getSuggestion(){
    String suggestion = StringPool.EMPTY;
    PolicyClassEnum policyClass = this.getLogEvent().getPolicyClass();
    if(PolicyClassEnum.FRAGILITY.equals(policyClass)){
      PolicyFragilityVO policyFragilityVO =  policyFragilityServiceLazyFunLoader.get().getPolicyFragilityById(this.getLogEvent().getPolicyId());
      suggestion = CharSequenceUtil.blankToDefault(policyFragilityVO.getPolicyFragilityHandleProposal(),StringPool.EMPTY);
    }
    return suggestion;
  }

  private static final String THREAT_SEVERITY = "threatSeverity";

  private static final String DIRECTION = "direction";

  private static final String REQ_URL_QUERY = "reqUrlQuery";

  private static final String SUGGESTION = "suggestion";

}
