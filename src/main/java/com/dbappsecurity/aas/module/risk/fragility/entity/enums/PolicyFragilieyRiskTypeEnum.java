package com.dbappsecurity.aas.module.risk.fragility.entity.enums;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 策略分类
 *
 * @author dylan.zhang1
 * @ClassName PolicyFragilityTypeEnum.java
 * @createTime 2025/9/26 15:27:00
 */
@Getter
@AllArgsConstructor
public enum PolicyFragilieyRiskTypeEnum {
  API1("API1", "API1:2023 损坏的对象级别授权"),
  API2("API2", "API2:2023 损坏的身份认证"),
  API3("API3", "API3:2023 损坏的对象属性级别授权"),
  API4("API4", "API4:2023 无限制的资源消耗"),
  API5("API5", "API5:2023 损坏的功能级别授权"),
  API6("API6", "API6:2023 无限制的访问敏感业务流"),
  API7("API7", "API7:2023 服务器端请求伪造"),
  API8("API8", "API8:2023 安全配置错误"),
  API9("API9", "API9:2023 库存管理不当"),
  API10("API10", "API10:2023 API的不安全使用"),
  WEB("WEB", "Web安全缺陷"),
  UNKNOWN("UNKNOWN", "未知策略类型");

  @JsonValue
  @EnumValue
  private final String value;
  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  /***
   * 通过value值获取枚举
   *
   * @param value
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyTypeEnum
   * @throws
   * @author dylan.zhang1
   * @date 2025/9/28 10:34
  */
  public static PolicyFragilieyRiskTypeEnum getEnumByValue(String value) {
    for (PolicyFragilieyRiskTypeEnum item : PolicyFragilieyRiskTypeEnum.values()) {
      if (StringUtils.equals(item.value, value)) {
        return item;
      }
    }
    return UNKNOWN;
  }

  /***
   * 通过枚举值获取对应的描述
   *
   * @param value 枚举值，支持接收一个逗号分隔的枚举值
   * @return java.lang.String 描述，支持返回一个逗号分隔的描述
   * @throws
   * @author dylan.zhang1
   * @date 2025/10/28 9:55
  */
  public static String getDescByValue(String value) {
    if (CharSequenceUtil.isNotBlank(value)){
      List<String> valueList = CharSequenceUtil.split(value, StringPool.COMMA);
      return CollectionUtil.join(valueList.stream().map(item -> getEnumByValue(item).desc).collect(Collectors.toList()), StringPool.COMMA);
    }
    return "";
  }

}
