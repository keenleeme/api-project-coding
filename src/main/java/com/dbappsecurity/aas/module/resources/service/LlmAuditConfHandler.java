package com.dbappsecurity.aas.module.resources.service;

import com.dbappsecurity.aas.common.aop.Handler;

/**
 * @author stream.shen
 * @ClassName MmlAuditConfHandler.java
 * @createTime 2025/8/25 13:58:00
 */
public class LlmAuditConfHandler extends Handler<Object> {

  public static final String LLM_AUDIT_CONF_TOPIC = "conf.llmAudit";

  @Override
  public String topic() {
    return LLM_AUDIT_CONF_TOPIC;
  }

}
