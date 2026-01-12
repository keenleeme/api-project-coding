package com.dbappsecurity.aas.exception;

import com.dbappsecurity.aas.common.ApiResponse;

/**
 * @author spike.wang
 * @version 1.0.0
 * @ClassName IErrorMessageBuilder.java
 * @Description 错误信息构建抽象接口
 * @createTime 2020/7/3 17:20:00
 */
@FunctionalInterface
public interface IExceptionMessageBuilder {


  /**
   * 构建错误信息
   *
   * @param e 接口发生的异常
   *
   * @return ApiResponse 根据此异常构建出的错误信息返回对象
   *
   * @author spike.wang
   * @date 2020/7/3 17:21
   */
  ApiResponse buildErrorMessage(Exception e);


}
