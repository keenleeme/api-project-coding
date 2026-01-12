package com.dbappsecurity.aas.module.risk.behavior.entity.enums;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyFragilieyRiskTypeEnum;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 行为策略类型
 *
 * @author dylan.zhang1
 * @ClassName PolicyBehaviorRiskTypeEnum.java
 * @createTime 2025/10/13 13:25:00
 */
@Getter
@AllArgsConstructor
public enum PolicyBehaviorRiskTypeEnum {

  ABNORMAL_LOGIN("1","异常登录"),

  DATA_CRAWLER("2","数据爬取"),

  frequently_access("3","高频访问"),

  business_fraud("4","业务欺诈"),

  data_leakage("5","数据泄露"),

  data_leave_boundary("6","数据出域/出境"),

  UNKNOWN("UNKNOWN","未知策略类型");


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
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyBehaviorRiskTypeEnum
   * @throws 
   * @author dylan.zhang1
   * @date 2025/10/13 13:35 
  */
  public static PolicyBehaviorRiskTypeEnum getEnumByValue(String value) {
    for (PolicyBehaviorRiskTypeEnum item : PolicyBehaviorRiskTypeEnum.values()) {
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
    if (CharSequenceUtil.isNotBlank( value)){
      List<String> valueList = CharSequenceUtil.split(value, StringPool.COMMA);
      return CollectionUtil.join(valueList.stream().map(item -> getEnumByValue(item).desc).collect(Collectors.toList()), StringPool.COMMA);
    }
    return "";
  }
}
