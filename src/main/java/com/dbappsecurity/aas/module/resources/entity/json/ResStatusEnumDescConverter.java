package com.dbappsecurity.aas.module.resources.entity.json;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 资源状态枚举描述转换器
 *
 * @author stream.shen
 * @ClassName ResStatusEnumDescConverter.java
 * @createTime 2022/11/24 10:49:00
 */
public class ResStatusEnumDescConverter extends StdConverter<ResStatusEnum,String> {

  @Override
  public String convert(ResStatusEnum resStatusEnum) {
    return resStatusEnum.getDesc();
  }
}
