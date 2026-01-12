package com.dbappsecurity.aas.module.hengnao.entity.convert;

import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 恒脑API接口描述序列化转换类
 *
 * @author zhen.li
 * @ClassName HengnaoApiDescStrConverter.java
 * @createTime 2024/8/12 19:35:00
 */
public class HengnaoApiDescStrSerializeConverter extends StdConverter<String, String> {

  @Override
  public String convert(String apiDesc) {
    if (HengnaoApiDescEnum.CHECK_VULNERABILITY.getDesc().equals(apiDesc)) {
      return "传统网络安全风险研判";
    }
    if (HengnaoApiDescEnum.RISK_FRAGILITY_JUDGE.getDesc().equals(apiDesc)) {
      return "数据安全风险研判";
    }
    if (HengnaoApiDescEnum.API_JUDGE.getDesc().equals(apiDesc)) {
      return "API识别";
    }
    return apiDesc;
  }
}
