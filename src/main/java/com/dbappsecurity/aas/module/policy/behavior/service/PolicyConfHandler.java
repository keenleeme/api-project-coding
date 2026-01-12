package com.dbappsecurity.aas.module.policy.behavior.service;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * @author stream.shen
 * @ClassName PolicyConfHandler.java
 * @createTime 2023/1/4 10:30:00
 */
public class PolicyConfHandler extends ApiResponseHandler {

  public static final String POLICY_CONF_TOPIC = "conf.policy";

  @Override
  public String topic() {
    return POLICY_CONF_TOPIC;
  }
  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return super.filter(t, point);
  }
}
