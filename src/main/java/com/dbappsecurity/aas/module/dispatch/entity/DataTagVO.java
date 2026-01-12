package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.dispatch.service.DataTagRecogintionRuleConfigHandler;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据标签视图类
 *
 * @author stream.shen
 * @ClassName DataTagVO.java
 * @createTime 2022/12/30 16:53:00
 */
@Data
@Accessors(chain = true)
public class DataTagVO implements Serializable {

  /**
   * 数据标签主键ID
   */
  private String dataTagId;

  /**
   * 数据标签名称
   */
  private String dataTagName;

  /**
   * 数据标签描述
   */
  private String dataTagComment;

  /**
   * 数据标签类别
   */
  private String dataTagCategory;

  /**
   * 数据标签等级
   */
  private Integer dataTagGrade;


  /**
   * 数据标签状态 disable 禁用，enable 启用
   */
  private StatusEnum dataTagStatus;

  /**
   *
   */
  private SourceEnum dataTagSource;

  /**
   * 数据标签识别规则
   */
  @JsonSerialize(converter = DataTagRecogintionRuleConfigHandler.class)
  private String dataTagRecognitionRule;

}
