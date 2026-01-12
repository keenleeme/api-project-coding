package com.dbappsecurity.aas.common.aop;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ReflectUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.HashedMap;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * 切面类
 *
 * @author stream.shen
 * @ClassName ConfPolicyAdvice.java
 * @createTime 2022/6/2 17:14:00
 */
@Slf4j
@Aspect
@Component
public class ReturningAdviceKafkaAspect {

  private static final Map<String, List<Handler>> HANDLER_CACHE_MAP = new HashMap<>();

  private final KafkaSender kafkaSender;

  public ReturningAdviceKafkaAspect(KafkaSender kafkaSender) {
    this.kafkaSender = kafkaSender;
  }

  @Around(value = "@annotation(com.dbappsecurity.aas.common.aop.ReturningAdviceKafka)")
  public Object aroundAdvice2(ProceedingJoinPoint point) throws Throwable {
    Object object = null;
    try {
      object = point.proceed();
      List<Handler> handlers = annotationPreProcessing(point);
      for (Handler handler : handlers) {
        handler.exec(kafkaSender, object, point);
      }
      return object;
    } catch (NoSuchMethodException noSuchMethodException) {
      log.error("反射获取对应Kafka主题失败：", noSuchMethodException);
      return object;
    } catch (Throwable throwable) {
      log.error("发生异常：", throwable);
      throw throwable;
    }
  }

  private List<Handler> annotationPreProcessing(ProceedingJoinPoint point) throws NoSuchMethodException {
    String methodName = point.getSignature().getName();
    String signature = point.getSignature().toString();
    if (!HANDLER_CACHE_MAP.containsKey(signature)) {
      Class<?> clazz = point.getTarget().getClass();
      Class<?>[] par = ((MethodSignature) point.getSignature()).getParameterTypes();
      Method method = clazz.getMethod(methodName, par);
      ReturningAdviceKafka aRak = method.getAnnotation(ReturningAdviceKafka.class);
      Class<? extends Handler>[] handlerClass = aRak.handler();
      List<Handler> handlers = CollectionUtil.set(false, handlerClass).stream().map(ReflectUtil::newInstance)
          .collect(Collectors.toList());
      HANDLER_CACHE_MAP.put(signature, handlers);
    }
    return HANDLER_CACHE_MAP.get(signature);
  }

  private static final Map<String, ReturningAdviceKafkaConfig> RETURNING_ADVICE_KAFKA_CACHE_MAP = new HashedMap<>();

  @Data
  public static class ReturningAdviceKafkaConfig {

    private List<Handler> handlerList;

    private boolean isSendImmediately;

    private TimeUnit timeUnit;

    private long timeValue;

  }

}




