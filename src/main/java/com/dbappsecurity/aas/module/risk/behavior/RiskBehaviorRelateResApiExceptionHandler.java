package com.dbappsecurity.aas.module.risk.behavior;

import com.lmax.disruptor.ExceptionHandler;
import java.lang.Thread.UncaughtExceptionHandler;

/**
 * 维护行为风险与API资源的关联关系异常处理类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorRelateResApiExceptionHandler.java
 * @createTime 2024/10/24 11:09:00
 */
public class RiskBehaviorRelateResApiExceptionHandler implements UncaughtExceptionHandler,
    ExceptionHandler<RiskBehaviorRelateResApiEvent> {

  @Override
  public void handleEventException(Throwable throwable, long l, RiskBehaviorRelateResApiEvent event) {

  }

  @Override
  public void handleOnStartException(Throwable throwable) {

  }

  @Override
  public void handleOnShutdownException(Throwable throwable) {

  }

  @Override
  public void uncaughtException(Thread t, Throwable e) {

  }
}
