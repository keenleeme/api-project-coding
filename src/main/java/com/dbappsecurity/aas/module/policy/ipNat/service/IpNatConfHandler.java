package com.dbappsecurity.aas.module.policy.ipNat.service;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * ip nat策略配置变更kafka消息发送处理器
 *
 * @author stream.shen
 * @ClassName ApiDivisionConfHandler.java
 * @createTime 2023/1/30 19:22:00
 */
public class IpNatConfHandler extends ApiResponseHandler {
  private static final String POLICY_CONF_TOPIC = "conf.ipNat";

  @Override
  public String topic() {
    return POLICY_CONF_TOPIC;
  }

  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return super.filter(t, point);
  }
}
