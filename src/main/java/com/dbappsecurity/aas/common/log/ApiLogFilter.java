package com.dbappsecurity.aas.common.log;

import cn.hutool.core.text.CharSequenceUtil;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.ServletRequestPathUtils;

/**
 * 接口日志记录统一过滤器
 *
 * @author spike.wang
 * @ClassName ApiLogFilter.java
 * @createTime 2021-5-17
 */
@Slf4j
@Component
@Order(1)
public class ApiLogFilter extends OncePerRequestFilter {

  /**
   * 未知接口的名称
   */
  private static final String UNKNOWN_API_NAME = "未知接口";

  /**
   * request属性名称，在request中保存此接口的@ApiLog注解，用于在请求信息暂存、前后取值。
   *
   * 类名 + 自定义后缀 的格式是Spring Web内部的request属性名称习惯，此处沿用此习惯，避免重名
   */
  private static final String API_LOG_REQUEST_ATTRIBUTE_NAME = ApiLogFilter.class.getName() + ".API_LOG";

  /**
   * 请求处理器映射关系，可以根据请求信息获取对应的接口
   */
  private final RequestMappingHandlerMapping requestMappingHandlerMapping;

  /**
   * 记录的日志最大长度（字节）
   */
  @Setter
  private static int maxLogSize = 1024;

  /**
   * 日志记录是否已禁用，已禁用的情况下直接放行，不再记录日志
   */
  @Setter
  private static boolean disabled = false;


  public ApiLogFilter(
      RequestMappingHandlerMapping requestMappingHandlerMapping) {
    this.requestMappingHandlerMapping = requestMappingHandlerMapping;
  }


  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    if (disabled) {
      //如果禁用了接口日志，则直接放行
      return true;
    }

    //此请求对应的处理方法的ControllerLog注解
    ApiLog apiLog = this.getRequestControllerAnnotation(request);

    request.setAttribute(API_LOG_REQUEST_ATTRIBUTE_NAME, apiLog);

    //是否记录API请求
    boolean logApi = true;
    if (apiLog != null) {
      //记录标准：当前API设置了记录日志，并且请求和响应至少记录一个
      logApi = apiLog.loggable() && (apiLog.logRequest() || apiLog.logResponse());
    }

    //不记录API日志，就不再走过滤器的逻辑了
    return !logApi;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest httpRequest, HttpServletResponse httpResponse, FilterChain chain)
      throws ServletException, IOException {

    //此请求对应的处理方法的ControllerLog注解
    ApiLog apiLog = (ApiLog) httpRequest.getAttribute(API_LOG_REQUEST_ATTRIBUTE_NAME);

    //是否记录请求信息，默认记录
    boolean logRequest = true;

    //是否记录响应信息，默认记录
    boolean logResponse = true;

    //接口名称
    String apiName = null;

    //日志等级
    String level = ApiLog.LEVEL_INFO;

    if (apiLog != null) {
      apiName = apiLog.value();
      level = apiLog.level();

      //是否记录请求信息
      logRequest = apiLog.logRequest();
      //是否记录响应信息
      logResponse = apiLog.logResponse();
    }

    if (CharSequenceUtil.isEmpty(apiName)) {
      apiName = UNKNOWN_API_NAME;
    }

    if (logRequest) {
      //把请求信息包装起来，在后面的处理器读取请求流的时候，自动复制对应的请求流
      RequestLoggingWrapper requestLoggingWrapper = new RequestLoggingWrapper(httpRequest, maxLogSize);
      httpRequest = requestLoggingWrapper;
      //此时如果没有请求体，则直接输出日志，如果有请求体，则会在请求体读取完成后自动输出日志
      logRequest(requestLoggingWrapper, level, apiName);
    }

    if (logResponse) {
      //把响应体包装起来，等待下文记录日志
      httpResponse = new ResponseLoggingWrapper(httpResponse, maxLogSize);
    }
    //接口开始处理的时间戳，此时间戳只有在记录响应信息时才有意义，所以如果不记录响应信息，则此处不必要记录请求处理开始时间戳
    //时间单位纳秒，这里绝对不使用System.currentTimeMillis()，因为系统时间戳可能会随着时间同步而修改，但nanoTime是自开机以来的纳秒，不会随着时间同步变化
    long apiStartTime = logResponse ? System.nanoTime() : 0;

    try {
      //调用链放行，执行业务操作
      chain.doFilter(httpRequest, httpResponse);
    } finally {
      if (httpRequest instanceof RequestLoggingWrapper) {
        //如果请求方法都已经结束了，请求流仍然一直未读到尽头，则直接刷新接口记录，确保接口的请求日志一定在响应日志之前输出
        //这种场景很少见，一般是接口方法中自己处理请求流，或者数据绑定时未读取完请求流就直接报错，后面不再继续读了，直接触发了响应
        //日志不会重复打印，因为如果日志已经输出过了，再次调用不会重复输出
        RequestLoggingWrapper requestLoggingWrapper = (RequestLoggingWrapper) httpRequest;
        requestLoggingWrapper.forceFlush();
      }
      if (logResponse) {
        //接口处理数据的耗时：业务方法耗时 + json生成耗时
        long apiEndTime = System.nanoTime();
        long apiCostMs = TimeUnit.NANOSECONDS.toMillis(apiEndTime - apiStartTime);
        //打印日志，记录响应报文
        logResponse((ResponseLoggingWrapper) httpResponse, level, apiName, apiCostMs);
      }
    }
  }


  /**
   * 获取当前请求处理方法的ControllerLog注解
   *
   * @param httpRequest 当前HTTP请求
   *
   * @return com.dbappsecurity.utils.log.ControllerLog 请求处理方法的ControllerLog注解
   *
   * @author spike.wang
   * @date 2022/4/11 11:08
   */
  private ApiLog getRequestControllerAnnotation(HttpServletRequest httpRequest) {
    ApiLog apiLogAnnotation = null;
    try {
      //解析一下请求，让Spring MVC把解析结果缓存到request属性中，下面获取处理器时要从request属性中读取
      //Spring Boot 2.6开始，Spring MVC默认的路径匹配默认策略由AntPathMatcher改为PathPatternParser，
      //所以获取处理器时，会依赖ServletRequestPathUtils.parseAndCache的结果，因此这里提前解析一下
      ServletRequestPathUtils.parseAndCache(httpRequest);
      //获取此HTTP请求对应的处理器
      HandlerExecutionChain handler = requestMappingHandlerMapping.getHandler(httpRequest);
      if (handler != null) {
        //请求处理器的处理方法
        HandlerMethod handlerMethod = (HandlerMethod) handler.getHandler();
        //处理器方法的 ControllerLog 注解
        apiLogAnnotation = handlerMethod.getMethodAnnotation(ApiLog.class);
      }
    } catch (Exception e) {
      log.trace("获取请求处理器失败", e);
    }

    return apiLogAnnotation;
  }


  /**
   * 记录请求信息。此时为异步记录，如果当前请求没有请求体，则直接输出日志，如果当前请求有请求体，则等待请求流读取完成后再输出日志
   *
   * @param request HTTP request包装对象
   * @param level   日志级别
   * @param apiName 接口名称
   *
   * @author spike.wang
   * @date 2021/5/17 16:26
   */
  private void logRequest(RequestLoggingWrapper request, String level, String apiName) {
    //异步记录，如果当前请求没有请求体，则直接输出日志，如果当前请求有请求体，则等待请求流读取完成后再输出日志
    request.log(requestBody -> {
      //请求URI，对应地址的问号前面的部分
      String uri = request.getRequestURI();
      //查询参数，对应地址的问号后面的部分
      String queryString = request.getQueryString();
      if (CharSequenceUtil.isNotEmpty(queryString)) {
        uri = uri + "?" + queryString;
      }
      //请求方法：GET、POST
      String requestMethod = request.getMethod();
      //打印日志
      log(level, "接口请求：{}，请求方法：{}，URI：{}，请求报文：{}", apiName, requestMethod, uri, requestBody);
    });
  }


  /**
   * 记录接口响应信息。
   *
   * @param response  HTTP response 包装对象
   * @param level     日志级别
   * @param apiName   接口名称
   * @param apiCostMs 接口处理耗时
   *
   * @author spike.wang
   * @date 2021/5/17 16:28
   */
  private void logResponse(ResponseLoggingWrapper response, String level, String apiName, long apiCostMs) {
    response.log(responseBody -> log(level, "接口响应：{}，响应耗时：{}ms，响应报文：{}", apiName, apiCostMs, responseBody));
  }

  /**
   * 执行日志打印
   *
   * @param level       日志级别
   * @param logTemplate 日志模板
   * @param arguments   日志参数列表
   *
   * @author spike.wang
   * @date 2021/5/17 16:29
   */
  private void log(String level, String logTemplate, Object... arguments) {
    switch (level) {
      case ApiLog.LEVEL_TRACE:
        log.trace(logTemplate, arguments);
        break;

      case ApiLog.LEVEL_DEBUG:
        log.debug(logTemplate, arguments);
        break;

      case ApiLog.LEVEL_INFO:
        log.info(logTemplate, arguments);
        break;

      case ApiLog.LEVEL_WARN:
        log.warn(logTemplate, arguments);
        break;

      case ApiLog.LEVEL_ERROR:
        log.error(logTemplate, arguments);
        break;

      default:
        log.info(logTemplate, arguments);
        break;
    }
  }


}
