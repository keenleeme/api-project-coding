package com.dbappsecurity.aas.module.notification.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 模板参数
 *
 * @author ning.liu
 * @ClassName TemplateParam.java
 * @createTime 2022/7/18 11:36:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TemplateParam implements Serializable {
  /**
   * 模板参数表达式
   */
  private String templateParamExp;
  /**
   * 模板参数说明
   */
  private String templateParamComment;
  /**
   * 模板参数值例子
   */
  private String templateParamExample;


}
