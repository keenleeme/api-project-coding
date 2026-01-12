package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonRawValue;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API资源视图类
 *
 * @author stream.shen
 * @ClassName ResApiVO.java
 * @createTime 2022/12/30 16:41:00
 */
@Data
@Accessors(chain = true)
public class ResApiVO implements Serializable  {

  /**
   * API主键ID
   */
  private String apiId;

  /**
   * API名称
   */
  private String apiName;

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * API接口路径，仅仅对原始url去除了?及其后面的所有字符串，在url路径中可能还包含着参数信息
   */
  private String apiPath;

  /**
   * API接口路径，结合apiPathSegments和apiParamConfig参数去除url中的参数用{???}字符串替换
   */
  private String apiRealPath;

  /**
   * api返回类型
   */
  private String apiContentType;

  /**
   * api部署域
   */
  private String apiDestDomain;

  /**
   * api访问域
   */
  private String apiSrcDomain;

  /**
   * API接口路径分段信息
   */
  @JsonRawValue
  private String apiPathSegments;

  /**
   * API参数位置配置
   */
  @JsonRawValue
  private String apiParamConfig;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * API类型
   */
  @CommaStr2List
  private String apiType;
}
