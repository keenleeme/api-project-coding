package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号访问API次数关联数据
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiRelatedInfoVO.java
 * @createTime 2023/9/21 10:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountAccessApiRelatedInfoVO implements Serializable {

  private static final long serialVersionUID = -6312923473896794850L;


  /**
   * API资源ID
   */
  private String apiId;

  /**
   * API资源名称
   */
  private String apiName;

  /**
   * 应用资源名称
   */
  private String appName;

}
