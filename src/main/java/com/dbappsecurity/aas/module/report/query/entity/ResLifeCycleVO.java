package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ResLifeCycleEnumDescConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产生命周期展示类
 *
 * @author zhen.li
 * @ClassName AssetLifeCycleVO.java
 * @createTime 2023/3/15 10:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResLifeCycleVO implements Serializable {

  private static final long serialVersionUID = 8084119075030627005L;

  /**
   * 生命周期
   */
  @JsonSerialize(converter = ResLifeCycleEnumDescConverter.class)
  private ResLifeCycleEnum resLifeCycleName;

  /**
   * 生命周期数量
   */
  private Long resLifeCycleNum;

  /**
   * 生命周期占比
   */
  private BigDecimal resLifeCycleRate;

}
