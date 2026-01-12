package com.dbappsecurity.aas.module.resources.service;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * 应用名称自动提取配置变更kafka消息发送处理器
 *
 * @author stream.shen
 * @ClassName AppNameFindConfHandler.java
 * @createTime 2024/2/27 11:12:00
 */
public class AppNameFindConfHandler extends ApiResponseHandler {

  public static final String APP_NAME_CONF_TOPIC = "conf.appNameFind";

  @Override
  public String topic() {
    return APP_NAME_CONF_TOPIC;
  }
  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return super.filter(t, point);
  }

}
