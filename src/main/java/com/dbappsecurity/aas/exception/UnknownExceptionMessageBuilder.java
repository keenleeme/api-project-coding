package com.dbappsecurity.aas.exception;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.i18n.I18N;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import java.sql.BatchUpdateException;
import java.sql.SQLException;
import java.sql.SQLSyntaxErrorException;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import org.apache.commons.collections4.MapUtils;
import org.apache.ibatis.exceptions.PersistenceException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;

/**
 * 未知异常的描述构建器
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName UnknownExceptionBuilder.java
 * @Description 未知异常的描述构建器
 * @createTime 2020/7/3 17:18:00
 */
public class UnknownExceptionMessageBuilder {

  private static final Map<String, IExceptionMessageBuilder> EXCEPTION_MESSAGE_BUILDER_MAPPING = new HashMap<>();

  private static final Map<String, String> EXCEPTION_CLASS_NAME = new HashMap<>();


  static {
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put(HttpMediaTypeNotSupportedException.class.getName(),
        UnknownExceptionMessageBuilder::handleHttpMediaTypeNotSupportedException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put(HttpMessageNotReadableException.class.getName(),
        UnknownExceptionMessageBuilder::handleHttpMessageNotReadableException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put(HttpRequestMethodNotSupportedException.class.getName(),
        UnknownExceptionMessageBuilder::handleHttpRequestMethodNotSupportedException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put(MethodArgumentNotValidException.class.getName(),
        UnknownExceptionMessageBuilder::handleMethodArgumentNotValidException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING
        .put("org.mybatis.spring.MyBatisSystemException", UnknownExceptionMessageBuilder::handleMyBatisSystemException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put("org.springframework.jdbc.BadSqlGrammarException",
        UnknownExceptionMessageBuilder::handleBadSqlGrammarException);
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put("org.springframework.dao.DataIntegrityViolationException",
        UnknownExceptionMessageBuilder::handleDataIntegrityViolationException);
    EXCEPTION_CLASS_NAME.put("org.springframework.dao.DuplicateKeyException", "error.message.9999.13");
    EXCEPTION_MESSAGE_BUILDER_MAPPING.put(CannotCreateTransactionException.class.getName(),
        UnknownExceptionMessageBuilder::handleDataIntegrityViolationException);

  }


  /**
   * 构建异常信息的返回对象
   *
   * @param e 接口抛出的异常
   *
   * @return com.dbappsecurity.utils.entity.CustomResponse 根据异常信息构建的返回对象
   *
   * @author spike.wang
   * @date 2020/7/3 19:13
   */
  static ApiResponse buildErrorMessage(Exception e) {
    //获取到异常的类名
    String exceptionClassName = e.getClass().getName();

    //构建出的返回对象
    ApiResponse apiResponse = null;

    //异常描述（当构建出的返回对象为空时使用）
    String exceptionDescription = ApiResponse.SYSTEM_ERROR;

    //先根据异常类型查找对应的处理器，如果找到了，则调用处理器来构建返回对象
    IExceptionMessageBuilder exceptionMessageBuilder = EXCEPTION_MESSAGE_BUILDER_MAPPING
        .get(exceptionClassName);
    if (exceptionMessageBuilder != null) {
      try {
        apiResponse = exceptionMessageBuilder.buildErrorMessage(e);
      } catch (Exception ignored) {
      }
    } else {
      //根据异常类型找不到对应的处理器，则尝试直接查找此异常类型的中文描述
      exceptionDescription = MapUtils
          .getString(EXCEPTION_CLASS_NAME, exceptionClassName, ApiResponse.SYSTEM_ERROR);
    }

    if (apiResponse == null) {
      //如果没有处理器构建出的返回对象，则此处创建一个返回对象
      apiResponse = new ApiResponse()
          .setCode(ApiResponse.SYSTEM_ERROR_CODE)
          .setMessage(I18N.getMessage(exceptionDescription));
    } else {
      //如果异常处理器成功构建出返回对象，则补全返回对象中缺失的信息
      if (StrUtil.isEmpty(apiResponse.getCode()) || StrUtil
          .equals(apiResponse.getCode(), ApiResponse.SUCCESS_CODE)) {
        //如果返回码为空，或返回码为默认值，则把返回码设为9999
        apiResponse.setCode(ApiResponse.SYSTEM_ERROR_CODE);
      }
      if (StrUtil.isEmpty(apiResponse.getMessage())) {
        apiResponse.setMessage(ApiResponse.SYSTEM_ERROR);
      }
      if (StrUtil.isEmpty(apiResponse.getTime())) {
        apiResponse.setTime(DateUtil.now());
      }
    }

    return apiResponse;
  }


  private static ApiResponse handleHttpMediaTypeNotSupportedException(Exception e) {
    HttpMediaTypeNotSupportedException httpMediaTypeNotSupportedException = (HttpMediaTypeNotSupportedException) e;
    String contentTypeStr = null;
    MediaType mediaType = httpMediaTypeNotSupportedException.getContentType();
    if (mediaType != null) {
      contentTypeStr = mediaType.toString();
    }

    String message;
    if (CharSequenceUtil.isEmpty(contentTypeStr)) {
      message = I18N.getMessage("error.message.9999.10");
    } else {
      message = I18N.getMessage("error.message.9999.16") + mediaType + I18N.getMessage("error.message.9999.17");
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(message);
  }


  private static ApiResponse handleHttpMessageNotReadableException(Exception e) {
    HttpMessageNotReadableException httpMessageNotReadableException = (HttpMessageNotReadableException) e;
    Throwable cause = httpMessageNotReadableException.getCause();
    String message = null;
    if (cause instanceof JsonParseException) {
      message = "error.message.9999.5" ;
    } else if (cause instanceof JsonMappingException) {
      message = "error.message.9999.9" ;
    } else if (cause instanceof JsonProcessingException) {
      message = "error.message.9999.6" ;
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(I18N.getMessage(message));
  }


  private static ApiResponse handleHttpRequestMethodNotSupportedException(Exception e) {
    HttpRequestMethodNotSupportedException httpRequestMethodNotSupportedException = (HttpRequestMethodNotSupportedException) e;
    String method = httpRequestMethodNotSupportedException.getMethod();
    String[] supportedMethods = httpRequestMethodNotSupportedException.getSupportedMethods();

    String message;

    if (CharSequenceUtil.isEmpty(method)) {
      message = I18N.getMessage("error.message.9999.4");
    } else if (ArrayUtil.isEmpty(supportedMethods)) {
      message = I18N.getMessage("error.message.9999.18") + method + I18N.getMessage("error.message.9999.19");
    } else {
      message = I18N.getMessage("error.message.9999.18") + method + I18N.getMessage("error.message.9999.20") + ArrayUtil
          .join(supportedMethods, "、");
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(message);
  }


  private static ApiResponse handleMethodArgumentNotValidException(Exception e) {
    MethodArgumentNotValidException methodArgumentNotValidException = (MethodArgumentNotValidException) e;
    StringJoiner messageJoiner = new StringJoiner("; ");
    methodArgumentNotValidException.getBindingResult().getAllErrors().forEach(error ->
        messageJoiner.add(error.getDefaultMessage()));
    String errorMessage = messageJoiner.toString();

    return new ApiResponse()
        .setCode(String.valueOf(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION.getCode()))
        .setMessage(errorMessage);
  }


  private static ApiResponse handleMyBatisSystemException(Exception e) {
    Throwable cause = e.getCause();
    String errorMessage = null;
    if (cause instanceof PersistenceException) {
      Throwable cause1 = cause.getCause();
      if (cause1 instanceof CannotGetJdbcConnectionException) {
        errorMessage = "error.message.9999.21" ;
      }
      if (cause1 instanceof MybatisPlusException) {
        Throwable cause2 = cause1.getCause();
        if (cause2 instanceof SQLException) {
          String message = cause2.getMessage();
          if (StrUtil.isNotEmpty(message) && message.contains("Illegal mix of collations")) {
            errorMessage = "error.message.9999.7" ;
          }
        }
      }
    }
    if (errorMessage == null) {
      errorMessage = "error.message.9999.11" ;
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(I18N.getMessage(errorMessage));
  }


  private static ApiResponse handleBadSqlGrammarException(Exception e) {
    Throwable cause = e.getCause();
    String errorMessage;
    if (cause instanceof SQLSyntaxErrorException) {
      String causeMessage = cause.getMessage();
      if (CharSequenceUtil.containsAny(causeMessage, "doesn't exist")) {
        errorMessage = "error.message.9999.12" ;
      } else {
        errorMessage = "error.message.9999.1" ;
      }
    } else if (cause instanceof BatchUpdateException batchUpdateException && batchUpdateException.getErrorCode() == 168) {
      //Code: 168. DB::Exception: AST is too big.
      errorMessage = "error.message.9999.23";
    } else {
      errorMessage = "error.message.9999.1" ;
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(I18N.getMessage(errorMessage));
  }

  private static ApiResponse handleDataIntegrityViolationException(Exception e) {
    String errorMessage = null;
    String causeMessage = e.getMessage();
    if (CharSequenceUtil.containsAny(causeMessage, "Incorrect string value")) {
      String specialCharacters = CharSequenceUtil.subBetween(causeMessage, "Incorrect string value: ", " for column");
      errorMessage = I18N.getMessage("error.message.9999.7");
      if (CharSequenceUtil.isNotEmpty(specialCharacters)) {
        errorMessage = errorMessage + ":" + specialCharacters;
      }
    } else {
      Throwable cause = e.getCause();
      if (cause instanceof SQLException) {
        SQLException sqlException = (SQLException) cause;
        String sqlState = sqlException.getSQLState();
        if ("22001".equals(sqlState)) {
          errorMessage = I18N.getMessage("error.message.9999.15");
        } else if (CharSequenceUtil.startWith(sqlState, "22")) {
          //PG错误码22系列：数据异常。如：需要个数字但传了非数字类型的数据、时间格式错误等，将来再细分
          errorMessage = I18N.getMessage("error.message.9999.22");
        } else if (CharSequenceUtil.startWith(sqlState, "08")) {
          //PG错误码08系列：数据库连接异常
          errorMessage = I18N.getMessage("error.message.9999.21");
        } else {
          //其他异常，全部归结为数据查询失败
          errorMessage = I18N.getMessage("error.message.9999.11");
        }
      }
    }

    return new ApiResponse()
        .setCode(ApiResponse.SYSTEM_ERROR_CODE)
        .setMessage(errorMessage);
  }

}
