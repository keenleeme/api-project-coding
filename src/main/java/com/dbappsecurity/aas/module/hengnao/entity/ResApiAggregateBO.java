package com.dbappsecurity.aas.module.hengnao.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API资源路径长度业务类
 *
 * @author zhen.li
 * @ClassName ResApiPathLengthBO.java
 * @createTime 2024/6/25 16:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiAggregateBO {

  /**
   * API资源路径长度
   * 例如：/api/v1/users/{id} 路径长度为4
   */
  private Integer apiPathLength;

  /**
   * API请求方式
   */
  private String apiMethod;

  /**
   * API数量
   */
  private Long apiNum;

}
