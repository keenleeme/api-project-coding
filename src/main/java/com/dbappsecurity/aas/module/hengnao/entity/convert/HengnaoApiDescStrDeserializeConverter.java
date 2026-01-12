package com.dbappsecurity.aas.module.hengnao.entity.convert;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;

/**
 * 恒脑API接口描述反序列化转换类
 *
 * @author zhen.li
 * @ClassName HengnaoApiDescStrDeserializeConverter.java
 * @createTime 2024/8/12 19:59:00
 */
public class HengnaoApiDescStrDeserializeConverter extends StdConverter<String, String> {

  @Override
  public String convert(String s) {
    List<String> apiDescList = new ArrayList<>();
    List<String> oldApiDescList = CharSequenceUtil.split(s, ",");
    for (String apiDesc : oldApiDescList) {
      switch (apiDesc) {
        case "传统网络安全风险研判" -> apiDescList.add(HengnaoApiDescEnum.CHECK_VULNERABILITY.getDesc());
        case "数据安全风险研判" -> apiDescList.add(HengnaoApiDescEnum.RISK_FRAGILITY_JUDGE.getDesc());
        case "API识别" -> apiDescList.add(HengnaoApiDescEnum.API_JUDGE.getDesc());
        case null, default -> apiDescList.add(apiDesc);
      }
    }
    return CharSequenceUtil.join(",", apiDescList);
  }
}
