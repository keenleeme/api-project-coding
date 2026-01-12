package com.dbappsecurity.aas.common.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 将接口返回数据发送给到指定Kafka主题中
 *
 * @author stream.shen
 * @ClassName ReturingAdviceKafka.java
 * @createTime 2022/6/2 17:31:00
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ReturningAdviceKafka {

  /**
   * 消息发送处理类
   *
   * @return java.lang.Class<?>[]
   *
   * @author stream.shen
   * @date 2022/6/10 10:15
   */
  Class<? extends Handler>[] handler() default {ApiResponseHandler.class};

}
