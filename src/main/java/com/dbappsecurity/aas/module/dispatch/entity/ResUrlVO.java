package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonRawValue;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * URL资源视图类
 *
 * @author zhen.li
 * @ClassName ResUrlVO.java
 * @createTime 2024/1/15 17:05:00
 */
@Data
@Accessors(chain = true)
public class ResUrlVO implements Serializable  {

  /**
   * URL主键ID
   */
  private String urlId;

  /**
   * URL名称
   */
  private String urlName;

  /**
   * URL接口方法
   */
  private String httpMethod;

  /**
   * URL接口路径，仅仅对原始url去除了?及其后面的所有字符串，在url路径中可能还包含着参数信息
   */
  private String urlPath;

  /**
   * URL接口路径，结合apiPathSegments和apiParamConfig参数去除url中的参数用{???}字符串替换
   */
  private String urlRealPath;

  /**
   * URL返回类型
   */
  private String urlContentType;

  /**
   * URL部署域
   */
  private String urlDestDomain;

  /**
   * URL访问域
   */
  private String urlSrcDomain;

  /**
   * API接口路径分段信息：{"0:"user","1":"1234"}（从API移动时保留的信息）
   */
  @JsonRawValue
  private String apiPathSegments;

  /**
   * API参数位置配置：[{"apiParamIndex": 0, "apiParamName": "id", "apiParamExample": "123"}]（从API移动时保留的信息）
   */
  @JsonRawValue
  private String apiParamConfig;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * URL类型
   */
  @CommaStr2List
  private String urlType;
}
