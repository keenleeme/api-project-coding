package com.dbappsecurity.aas.module.aidsc.delivery;


import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogTag;

/**
 * Aidsc审计日志事件对象类
 *
 * @author stream.shen
 * @ClassName AuditLogEvent4Aidsc.java
 * @createTime 2024/7/5 10:54:00
 */
public class AuditLogEvent4Aidsc extends LogEvent4Aidsc<AuditLogEvent> {

  public AuditLogEvent4Aidsc(AuditLogEvent logEvent) {
    super(logEvent);
  }

  @Override
  public String lookupTemplateKey(String key) {
    Object value = switch (key) {
      case AuditLogTag.FILE_ID_ALL -> this.getFileIdAll();
      case AuditLogTag.FILE_MD5_ALL -> this.getFileMd5All();
      case AuditLogTag.FILE_NAME_ALL -> this.getFileNameAll();
      case AuditLogTag.REQ_URL -> this.getReqUrl();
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

  private String getReqUrl() {
    return CharSequenceUtil.sub(this.quote(this.getLogEvent().getReqUrl()),
        0,5000);
  }

}
