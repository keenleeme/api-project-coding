package com.dbappsecurity.aas.exception;

/**
 * 外界输入信息解析异常
 *
 * @author spike.wang
 * @ClassName ParsingException.java
 * @createTime 2022/5/25 23:24:00
 */
public class ParsingException extends RuntimeException {


  public ParsingException(String message) {
    super(message);
  }


  public ParsingException(String message, Throwable cause) {
    super(message, cause);
  }

}
