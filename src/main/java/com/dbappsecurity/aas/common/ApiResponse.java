package com.dbappsecurity.aas.common;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonView;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API响应统一实体
 *
 * 为了保证接口返回报文的可读性以及对外说明的字段意义，返回数据必须是一个自定义的对象且实现Serializable接口，
 * 不能直接返回数组、集合、字符串、数字、布尔等原始数据，必须经过实体类的二次包装
 *
 * @author DemonJun
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ApiResponse<T extends Serializable> implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 返回码：成功
   */
  public static final String SUCCESS_CODE = "0";

  /**
   * 返回码：系统异常
   */
  public static final String SYSTEM_ERROR_CODE = "9999";

  /**
   * 返回消息：成功
   */
  public static final String SUCCESS_MESSAGE = "成功";

  /**
   * 接口错误返回消息兜底：系统异常
   */
  public static final String SYSTEM_ERROR = "系统异常";

  /**
   * API返回码，默认0成功
   */
  @JsonView({CommonField.class})
  private String code;

  /**
   * API返回消息，默认成功
   */
  @JsonView({CommonField.class})
  private String message;

  /**
   * 返回数据
   */
  @JsonView({CommonField.class})
  private T data;

  /**
   * 接口响应时间
   */
  @JsonView({CommonField.class})
  private String time;

  /**
   * 带有返回数据的构造，接口状态为成功
   *
   * @param data 返回数据
   *
   * @author spike.wang
   * @date 2022/4/15 11:43
   */
  public ApiResponse(T data) {
    this();
    this.data = data;
  }

  /**
   * 无参构造，接口状态成功，无返回数据
   *
   * @author spike.wang
   * @date 2022/4/15 11:44
   */
  public ApiResponse() {
    this.code = SUCCESS_CODE;
    this.message = SUCCESS_MESSAGE;
    this.time = DateUtil.now();
  }

  /**
   * 构建成功响应的报文
   *
   * @param data 返回数据
   *
   * @return com.dbappsecurity.aas.common.ApiResponse 构建出的响应状态为成功的报文
   *
   * @author spike.wang
   * @date 2022/4/15 11:45
   */
  public static <T extends Serializable> ApiResponse<T> success(T data) {
    return new ApiResponse<>(data);
  }

  /**
   * 接口响应的JsonView，便于各个API在做JsonView时做接口继承
   */
  public interface CommonField {

  }
}
