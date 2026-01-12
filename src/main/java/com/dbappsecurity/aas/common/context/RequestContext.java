package com.dbappsecurity.aas.common.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Data;
import lombok.experimental.Accessors;
import org.slf4j.MDC;

/**
 * 请求上下文信息的统一抽象
 *
 * @author spike.wang
 * @ClassName RequestContext.java
 * @createTime 2023/2/20 22:02:00
 */
@Data
@Accessors(chain = true)
public class RequestContext {

  /**
   * 绑定当前线程与上下文的关联关系，使用TTL来实现父子线程和线程池的上下文传递
   */
  private static final TransmittableThreadLocal<RequestContext> LOCAL_CONTEXT = new TransmittableThreadLocal<>();

  /**
   * requestId与上下文的关联关系
   */
  private static final Map<String, RequestContext> REQUEST_ID_CONTEXT_MAPPING = new ConcurrentHashMap<>();

  /**
   * RequestId在MDC中的key名称，用于打到日志中
   */
  private static final String REQUEST_ID_MDC = "requestId";

  /**
   * 请求ID
   */
  private String requestId;

  /**
   * 请求用户
   */
  private UserInfo userInfo;

  /**
   * 客户端IP
   */
  private String clientIp;

  /**
   * 请求时的线程
   */
  private Thread requestThread;


  public RequestContext() {
    LOCAL_CONTEXT.set(this);
    this.requestThread = Thread.currentThread();
  }


  public void setRequestId(String requestId) {
    this.requestId = requestId;
    MDC.put(REQUEST_ID_MDC, " [" + requestId + "]");

    REQUEST_ID_CONTEXT_MAPPING.put(requestId, this);
  }

  /**
   * 获取当前线程上下文的RequestContext对象
   *
   * @return java.util.Optional<com.dbappsecurity.aas.common.context.RequestContext>
   * 当前线程上下文的RequestContext，可能为空
   *
   * @author spike.wang
   * @date 2023/8/8 16:05
   */
  public static Optional<RequestContext> get() {
    RequestContext requestContext = LOCAL_CONTEXT.get();

    return Optional.ofNullable(requestContext);
  }

  /**
   * 根据requestId获取RequestContext对象
   *
   * @param requestId 要查询的requestId
   *
   * @return java.util.Optional<com.dbappsecurity.aas.common.context.RequestContext> 获取到的RequestContext对象，可能为空
   *
   * @author spike.wang
   * @date 2023/8/8 16:10
   */
  public static Optional<RequestContext> getByRequestId(String requestId) {
    RequestContext requestContext = REQUEST_ID_CONTEXT_MAPPING.get(requestId);

    return Optional.ofNullable(requestContext);
  }

  /**
   * 从ThreadLocal中获取当前请求上下文，如果不存在，则创建并绑定到当前线程上下文中
   *
   * @return com.dbappsecurity.aas.common.context.RequestContext 获取或者创建到的请求上下文
   *
   * @author spike.wang
   * @date 2023/8/8 10:58
   */
  public static RequestContext getOrBuild() {
    return get()
        .orElseGet(RequestContext::new);
  }

  /**
   * 从当前线程上下文中清除RequestContext及其关联对象
   *
   * @author spike.wang
   * @date 2023/8/8 16:04
   */
  public static void clear() {
    get().map(RequestContext::getRequestId)
        .ifPresent(REQUEST_ID_CONTEXT_MAPPING::remove);
    LOCAL_CONTEXT.remove();
    MDC.remove(REQUEST_ID_MDC);
  }


}
