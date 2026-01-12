package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API资源AI解读数据聚合业务类
 *
 * @author zhen.li
 * @ClassName ResApiAiInterpretationMergeBo.java
 * @createTime 2024/7/1 16:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiAiInterpretationMergeBo {

  /**
   * AI解读业务类型
   */
  private String aiInterpretationBusinessType;

  /**
   * AI解读业务类型分析描述
   */
  private String aiInterpretationBusinessTypeAnalysis;

  /**
   * API数量
   */
  private Integer apiNum;

}
