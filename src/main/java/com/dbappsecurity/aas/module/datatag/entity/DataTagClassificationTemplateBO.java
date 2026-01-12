package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 数据标签分类分级模板业务类
 *
 * @author zhen.li
 * @ClassName DataTagClassificationTemplateBO.java
 * @createTime 2022/12/29 15:03:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagClassificationTemplateBO implements Serializable {

  private static final long serialVersionUID = 7670440993880243408L;

  /**
   * 数据标签分类分级模板ID
   */
  @NotBlank(message = "数据标签分类分级模板ID不能为空")
  private String dataTagClassificationTemplateId;

}
