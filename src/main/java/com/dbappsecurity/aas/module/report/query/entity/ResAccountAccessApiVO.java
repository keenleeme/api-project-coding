package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.common.order.OrderByField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号访问API次数展示类
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiVO.java
 * @createTime 2023/9/21 10:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountAccessApiVO implements Serializable {

  private static final long serialVersionUID = 8979315606979210507L;

  /**
   * 唯一键ID
   */
  private String accountAccessApiId;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * API资源ID
   */
  private String apiId;

  /**
   * 账号资源ID
   */
  private String accountId;

  /**
   * API名称
   */
  private String apiName;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * API接口方法
   */
  private String apiMethod;

  /**
   * API接口路径
   */
  @OrderByField(orderSql = "apiPath")
  private String apiPath;

  /**
   * 账号内容
   */
  @OrderByField(orderSql = "accountValue")
  private String accountValue;

  /**
   * 账号访问API次数
   */
  @OrderByField(orderSql = "accountAccessApiTimes")
  private Long accountAccessApiTimes;

}
