package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.fasterxml.jackson.annotation.JsonRawValue;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源视图类
 *
 * @author stream.shen
 * @ClassName ResAppVO.java
 * @createTime 2022/12/30 16:29:00
 */
@Data
@Accessors(chain = true)
public class ResAppVO implements Serializable {

  /**
   * 应用ID
   */
  private String appId;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用IP_Port
   */
  @JsonRawValue
  private String appIpPort;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * 应用主类别
   */
  private String appMainClass;

  /**
   * 应用子类别
   */
  private String appSubClass;

  /**
   * 应用状态 不重要/unimportant、确认/confirmed、关键/pivotal、/未标识/unidentified
   */
  private ResStatusEnum appStatus;

}
