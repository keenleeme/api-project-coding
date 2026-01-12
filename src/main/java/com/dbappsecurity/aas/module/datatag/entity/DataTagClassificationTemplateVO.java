package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签分类分级模板展示类
 *
 * @author zhen.li
 * @ClassName DataTagClassificationTemplateVO.java
 * @createTime 2022/12/26 15:23:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagClassificationTemplateVO extends DataTagClassificationTemplate {

  private static final long serialVersionUID = 646749211941710314L;

}
