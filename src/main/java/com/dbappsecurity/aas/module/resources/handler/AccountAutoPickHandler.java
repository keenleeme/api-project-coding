package com.dbappsecurity.aas.module.resources.handler;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * 账号自动提取配置更新发送Kafka通知处理器
 *
 * @author zhen.li
 * @ClassName AccountAutoPickHandler.java
 * @createTime 2024/2/27 15:30
 */
@Slf4j
public class AccountAutoPickHandler extends ApiResponseHandler {

  public static final String ACCOUNT_AUTO_PICK_TOPIC = "conf.accountAutoPick";

  @Override
  public String topic() {
    return ACCOUNT_AUTO_PICK_TOPIC;
  }

  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return super.filter(t, point);
  }
}
