package com.dbappsecurity.aas.module.dispatch.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ip nat策略下发视图类
 *
 * @author stream.shen
 * @ClassName AllIpNatPolicyVO.java
 * @createTime 2023/3/30 14:58:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllIpNatPolicyVO implements Serializable {

  /**
   * ip nat策略配置主键
   */
  private String ipNatId;

  /**
   * xff名称
   */
  private String xffKey;

  /**
   * 位置 0-自定义 1-首位 2 末尾
   */
  private Integer place;

  /**
   * 自定义位置
   */
  private Integer customPlace;

  /**
   * ip过滤规则
   */
  private String ipFilter;

  /**
   * 优先级(数字越大优先级越小)
   */
  private Integer priority;

}
