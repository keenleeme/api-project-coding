package com.dbappsecurity.aas.interceptor;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.common.context.UserInfo;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 请求信息提取拦截器，用于提取前端调用的RequestID等内容并放入上下文
 *
 * @author spike.wang
 * @ClassName RequestInfoInterceptor.java
 * @createTime 2023/2/20 21:01:00
 */
@Slf4j
public class RequestInfoInterceptor implements HandlerInterceptor {

  /**
   * RequestId请求头名称
   */
  private static final String HEADER_NAME_REQUEST_ID = "requestid";

  /**
   * 鉴权信息请求头名称
   */
  private static final String HEADER_NAME_AAS_AUTHORITY = "aas-authority";

  /**
   * 客户端IP请求头名称
   */
  private static final String HEADER_NAME_X_FORWARDED_FOR = "x-forwarded-for";


  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

    // requestId提取开始
    String requestId = request.getHeader(HEADER_NAME_REQUEST_ID);
    if (CharSequenceUtil.isNotBlank(requestId)) {
      RequestContext requestContext = RequestContext.getOrBuild();
      requestContext.setRequestId(requestId);
    }

    //用户认证信息提取开始
    String aasAuthorityHeader = request.getHeader(HEADER_NAME_AAS_AUTHORITY);
    if (CharSequenceUtil.isNotBlank(aasAuthorityHeader)) {
      RequestContext requestContext = RequestContext.getOrBuild();
      try {
        UserInfo userInfo = this.parseUserInfo(aasAuthorityHeader);
        requestContext.setUserInfo(userInfo);
      } catch (Exception e) {
        log.warn("无法解析用户登录信息，已忽略", e);
      }
    }

    //客户端IP提取开始
    String clientIp = request.getHeader(HEADER_NAME_X_FORWARDED_FOR);
    if (CharSequenceUtil.isNotBlank(clientIp)) {
      RequestContext requestContext = RequestContext.getOrBuild();
      requestContext.setClientIp(clientIp);
    }

    return HandlerInterceptor.super.preHandle(request, response, handler);
  }


  /**
   * 从请求头中解析登录的用户信息
   *
   * @param aasAuthorityHeader 请求头中的用户信息
   *
   * @return 解析到的的用户对象
   *
   * @author spike.wang
   * @date 2022/11/30 23:22
   */
  private UserInfo parseUserInfo(String aasAuthorityHeader) {
    String aasAuthorityJson = Base64.decodeStr(aasAuthorityHeader, StandardCharsets.UTF_8);

    return JacksonUtil.readJsonString(aasAuthorityJson, UserInfo.class);
  }


  @Override
  public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
    RequestContext.clear();
  }
}
