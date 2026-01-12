package com.dbappsecurity.aas.module.api.type.mark.service;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * API类型打标策略变更kafka通知实现类
 * @author stream.shen
 * @ClassName PolicyConfHandler.java
 * @createTime 2023/1/4 10:30:00
 */
public class ApiTypeMarkConfHandler extends ApiResponseHandler {

  public static final String API_TYPE_MARK_CONF_TOPIC = "conf.apiTypeMark";

  @Override
  public String topic() {
    return API_TYPE_MARK_CONF_TOPIC;
  }
  
  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return super.filter(t, point);
  }
}
