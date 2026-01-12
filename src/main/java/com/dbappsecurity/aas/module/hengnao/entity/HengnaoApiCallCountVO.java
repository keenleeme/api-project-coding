package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.module.hengnao.entity.convert.HengnaoApiDescStrSerializeConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API调用次数统计展示类
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallCountVO.java
 * @createTime 2024/8/8 16:10:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoApiCallCountVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -4035790353841779671L;

  /**
   *  恒脑API调用类型描述
   */
  @JsonSerialize(converter = HengnaoApiDescStrSerializeConverter.class)
  private String hengnaoApiDesc;

  /**
   * 失败信息
   */
  private String failureInfo;

  /**
   * 调用失败次数
   */
  private Long failureCallCount;

  /**
   * 调用总次数
   */
  private Long callCount;

}
