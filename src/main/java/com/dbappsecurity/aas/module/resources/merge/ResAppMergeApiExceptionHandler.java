package com.dbappsecurity.aas.module.resources.merge;

import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.lmax.disruptor.ExceptionHandler;
import java.lang.Thread.UncaughtExceptionHandler;

/**
 * TODO:
 * @author stream.shen
 * @ClassName ResAppMergeApiExceptionHandler.java
 * @createTime 2023/8/22 17:44:00
 */
public class ResAppMergeApiExceptionHandler implements UncaughtExceptionHandler,
    ExceptionHandler<ResApi> {

  @Override
  public void handleEventException(Throwable throwable, long l, ResApi resApi) {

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
