package com.dbappsecurity.aas.module.resources.entity.json;

import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 资源生命周期描述转换类
 *
 * @author stream.shen
 * @ClassName ResLifeCycleEnumDescConverter.java
 * @createTime 2022/11/24 11:25:00
 */
public class ResLifeCycleEnumDescConverter extends StdConverter<ResLifeCycleEnum,String> {

  @Override
  public String convert(ResLifeCycleEnum resLifeCycleEnum) {
    return resLifeCycleEnum.getDesc();
  }
}
