package com.dbappsecurity.aas.module.notification.send;

/**
 * 未开启发送异常
 *
 * @author stream.shen
 * @ClassName DisableSendException.java
 * @createTime 2022/7/15 14:29:00
 */
public class DisableSendException extends RuntimeException{

  public DisableSendException(String s) {
    super(s);
  }
}
