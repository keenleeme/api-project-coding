package com.dbappsecurity.aas.module.dispatch.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.dispatch.service.PolicyIgnoreRuleConfigHandler.PolicyIgnoreMergeConfig;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 脆弱性、行为 策略 例外(忽略)规则处理器
 *
 * @author stream.shen
 * @ClassName PolicyIgnoreRuleConfigHandler.java
 * @createTime 2023/1/2 18:03:00
 */
@Slf4j
public class PolicyIgnoreRuleConfigHandler extends StdConverter<String, PolicyIgnoreMergeConfig> {

  @Override
  public PolicyIgnoreMergeConfig convert(String s) {
    return convertStr(s);
  }

  /**
   * 转换函数
   *
   * @param s	数据库中保存的json格式字符串
   * @return com.dbappsecurity.aas.module.dispatch.service.PolicyIgnoreRuleConfigHandler.PolicyIgnoreMergeConfig 下发给后端的聚合数据对象
   * @throws
   * @author stream.shen
   * @date 2023/1/3 10:31
  */
  public static PolicyIgnoreMergeConfig convertStr(String s) {
    try {
      PolicyIgnoreMergeConfig mergeConfig = new PolicyIgnoreMergeConfig();
      if (CharSequenceUtil.isBlank(s)) {
        log.warn("脆弱性、行为策略 例外规则 数据库中保存的数据为空字符串，默认返回空参数，数据库原始数据为：{}", s);
        return mergeConfig;
      }
      List<PolicyIgnoreRuleConfig> ignoreRuleConfigList = JSONObject.parseArray(s, PolicyIgnoreRuleConfig.class);
      if (CollectionUtil.isEmpty(ignoreRuleConfigList)) {
        log.debug("脆弱性、行为策略 例外规则 数据库中保存的数据未包含例外规则元素，默认返回空参数，数据库原始数据为：{}", s);
        return mergeConfig;
      }
      Map<PolicyIgnoreRuleClassEnum, List<PolicyIgnoreRuleConfig>> policyIgnoreRuleClassGroupMap = ignoreRuleConfigList.stream()
          .collect(Collectors.groupingBy(PolicyIgnoreRuleConfig::getIgnoreRuleClass));
      mergePolicyIgnoreRuleList(policyIgnoreRuleClassGroupMap.get(PolicyIgnoreRuleClassEnum.IP), mergeConfig,
          PolicyIgnoreMergeConfig::setIgnoreIp);
      mergePolicyIgnoreRuleList(policyIgnoreRuleClassGroupMap.get(PolicyIgnoreRuleClassEnum.ACCOUNT), mergeConfig,
          PolicyIgnoreMergeConfig::setIgnoreAccountIdList);
      mergePolicyIgnoreRuleList(policyIgnoreRuleClassGroupMap.get(PolicyIgnoreRuleClassEnum.API), mergeConfig,
          PolicyIgnoreMergeConfig::setIgnoreApiIdList);
      mergePolicyIgnoreRuleList(policyIgnoreRuleClassGroupMap.get(PolicyIgnoreRuleClassEnum.APP), mergeConfig,
          PolicyIgnoreMergeConfig::setIgnoreAppIdList);
      return mergeConfig;
    } catch (Exception e) {
      log.error("脆弱性、行为策略 例外规则 数据库中数据转换异常：{}，默认返回空参数", e.getMessage(), e);
      return new PolicyIgnoreMergeConfig();
    }
  }

  /**
   * 例外数据聚合 赋值
   *
   * @param policyIgnoreRuleConfigList 根据{@link PolicyIgnoreRuleConfig#ignoreRuleClass}分组后的例外规则集合
   * @param mergeConfig                下发给后端的聚合数据对象
   * @param biConsumer                 双参数消费者，用于指定对mergeConfig参数的赋值操作
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/1/3 10:20
   */
  private static void mergePolicyIgnoreRuleList(List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigList,
      PolicyIgnoreMergeConfig mergeConfig, BiConsumer<PolicyIgnoreMergeConfig, List<String>> biConsumer) {
    if (CollectionUtil.isNotEmpty(policyIgnoreRuleConfigList)) {
      List<String> mergeIgnoreValueList = policyIgnoreRuleConfigList.stream()
          .flatMap(el -> el.getIgnoreValueList().stream()).distinct().collect(Collectors.toList());
      biConsumer.accept(mergeConfig, mergeIgnoreValueList);
    }
  }

  /**
   * 策略下发例外规则合并对象类
   */
  @Data
  @Accessors(chain = true)
  public static class PolicyIgnoreMergeConfig {

    /**
     * 忽略IP集合
     */
    private List<String> ignoreIp;

    /**
     * 忽略账号资源主键ID集合
     */
    private List<String> ignoreAccountIdList;

    /**
     * 忽略应用资源主键ID集合
     */
    private List<String> ignoreAppIdList;

    /**
     * 忽略API资源主键ID集合
     */
    private List<String> ignoreApiIdList;

    public PolicyIgnoreMergeConfig() {
      this.ignoreIp = Collections.emptyList();
      this.ignoreAccountIdList = Collections.emptyList();
      this.ignoreAppIdList = Collections.emptyList();
      this.ignoreApiIdList = Collections.emptyList();
    }
  }

}
