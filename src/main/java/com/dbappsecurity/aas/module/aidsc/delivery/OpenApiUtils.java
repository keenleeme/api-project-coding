package com.dbappsecurity.aas.module.aidsc.delivery;

import java.util.List;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.codec.digest.DigestUtils;

/**
 * Aidsc 数据安全管控平台OpenApi工具类
 *
 * @author stream.shen
 * @ClassName OpenApiUtis.java
 * @createTime 2022/9/9 14:39:00
 */
public class OpenApiUtils {

  /**
   * 获取构建请求体的Builder
   *
   * @param user  用户名
   * @param token token值
   *
   * @return com.dbappsecurity.aas.module.log.delivery.aidsc.entity.OpenApiRequestBody.OpenApiRequestBodyBuilder
   *
   * @author stream.shen
   * @date 2022/9/9 14:44
   */
  public static OpenApiRequestBody.OpenApiRequestBodyBuilder reqBodyBuild(String user, String token) {
    Long timestamp = System.currentTimeMillis();
    return OpenApiRequestBody.builder()
        .user(user)
        .timestamp(timestamp)
        .sign(getSign(user, token, timestamp));
  }

  /**
   * 获取sign
   *
   * @param user      账号名称
   * @param token     token
   * @param timestamp 时间戳
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/9/9 14:40
   */
  public static String getSign(String user, String token, Long timestamp) {
    return encrypt(timestamp + user + token);
  }

  /**
   * 加密方式
   *
   * @param str 需要加密的字符串
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/9/9 14:41
   */
  private static String encrypt(String str) {
    return DigestUtils.md5Hex(str);
  }

  /**
   * 请求body对象
   *
   * @author stream.shen
   * @ClassName OpenApiRequestBody.java
   * @createTime 2022/9/9 14:39:00
   */
  @Data
  @Builder
  public static class OpenApiRequestBody<T, V> {

    /**
     * 数据形式数据
     */
    private List<T> dataValues;
    /**
     * 对象形式数据
     */
    private V data;
    /**
     * 数据量(条)
     */
    private Integer total;
    /**
     * 加密之后的token值
     */
    private String sign;
    /**
     * 请求发起时间戳
     */
    private Long timestamp;
    /**
     * 第三方系统用户名
     */
    private String user;
    /**
     * 单位注册码
     */
    private String registerCode;
  }

  /**
   * 响应body对象
   *
   * @author stream.shen
   * @ClassName OpenApiRequestBody.java
   * @createTime 2022/9/9 14:39:00
   */
  @Data
  @Builder
  public static class OpenApiResponseBody<T>{
    /**
     * 接口状态码
     */
    private String errorCode;
    /**
     * 接口消息
     */
    private String errorMessage;
    /**
     * 接口数据
     */
    private T data;
    /**
     * 是否成功 true-成功 false-失败
     */
    private boolean success;
  }

}

