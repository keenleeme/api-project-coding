package com.dbappsecurity.aas.exception;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.i18n.I18N;

/**
 * 异常构建工具类
 *
 * @author DemonJun
 * @version 1.0.0
 * @ClassName ServiceExceptionUtil.java
 * @Description
 * @createTime 2019-07-22 16:01:00
 */
public class ServiceExceptionUtil {

  /**
   * 异常信息messageKey统一前缀
   */
  public static final String EXCEPTION_MESSAGE_KEY_PREFIX = "error.message.";


  private ServiceExceptionUtil() {
  }


  /**
   * 根据异常枚举和消息参数构建异常
   *
   * @param exceptionEnum 异常枚举
   * @param args          消息参数
   *
   * @return com.dbappsecurity.utils.exception.ServiceException 构建出的异常
   *
   * @author spike.wang
   * @date 2021/4/16 15:33
   */
  public static ServiceException buildException(ExceptionEnum exceptionEnum, Object... args) {
    return buildException(exceptionEnum, null, null, args);
  }


  /**
   * 根据异常枚举、消息子键、参数构建异常
   *
   * @param exceptionEnum 异常枚举
   * @param subKey        消息子键
   * @param args          拼接异常信息时的参数
   *
   * @return com.dbappsecurity.utils.exception.ServiceException 构建出的异常
   *
   * @author spike.wang
   * @date 2021/4/16 15:30
   */
  public static ServiceException buildException(ExceptionEnum exceptionEnum, String subKey, Object... args) {
    return buildException(exceptionEnum, subKey, null, args);
  }


  /**
   * 构建异常，填充错误信息，填充异常原因
   *
   * @param exceptionEnum 异常枚举
   * @param cause         造成此异常的原始异常
   * @param args          拼接异常信息时的字符串参数
   *
   * @return com.dbappsecurity.utils.exception.ServiceException 构建出的异常
   *
   * @author spike.wang
   * @date 2021/3/10 21:09
   */
  public static ServiceException buildException(ExceptionEnum exceptionEnum, Throwable cause, Object... args) {
    return buildException(exceptionEnum, null, cause, args);
  }


  /**
   * 构建异常，填充错误信息，填充异常原因
   *
   * @param exceptionEnum 异常枚举
   * @param subKey        异常信息多语言文件中的子key（错误码后面的key）
   * @param cause         造成此异常的原始异常
   * @param args          拼接异常信息时的字符串参数
   *
   * @return com.dbappsecurity.utils.exception.ServiceException 构建出的异常
   *
   * @author spike.wang
   * @date 2021/3/10 21:11
   */
  public static ServiceException buildException(ExceptionEnum exceptionEnum, String subKey, Throwable cause,
      Object... args) {
    //错误码
    String code;
    if (exceptionEnum != null) {
      // 错误码是异常枚举中的错误码
      code = String.valueOf(exceptionEnum.getCode());
    } else {
      // 默认错误码是9999
      code = ApiResponse.SYSTEM_ERROR_CODE;
    }

    // 根据固定前缀和错误码，拼接messageKey
    String messageKey = EXCEPTION_MESSAGE_KEY_PREFIX + code;
    if (subKey != null) {
      // 如果同一种异常枚举有更细分的错误信息，则把更详细的错误信息key拼进去，用于精确选择错误信息
      messageKey += "." + subKey;
    }
    //根据用户的语言设置返回国际化语言内容
    String message = I18N.getMessage(messageKey, args);

    // 根据错误码和异常信息构建异常类
    ServiceException serviceException = ServiceException.builder().code(code)
        .message(message).build();
    if (cause != null) {
      // 如果填了异常原因，则把异常原因也放进去
      serviceException.initCause(cause);
    }

    return serviceException;
  }

}
