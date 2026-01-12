package com.dbappsecurity.aas.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.util.StringUtils;

/**
 * 策略配置解析工具类
 *
 * @author zhen.li
 * @ClassName RuleConfigParserUtil.java
 * @createTime 2025/9/10 16:32:00
 */
public class RuleConfigParserUtil {

  /**
   * 解析规则配置JSON，提取所有dataTagId并去重
   *
   * @param ruleConfigJson 规则配置JSON字符串
   * @return 去重后的dataTagId列表
   */
  public static List<String> extractDataTagIds(String ruleConfigJson) {
    if (!StringUtils.hasText(ruleConfigJson)) {
      return new ArrayList<>();
    }

    try {
      JSONObject rootConfig = JSON.parseObject(ruleConfigJson);
      Set<String> dataTagIdSet = new HashSet<>();
      extractDataTagIdsRecursive(rootConfig, dataTagIdSet);
      return new ArrayList<>(dataTagIdSet);
    } catch (Exception e) {
      throw new RuntimeException("解析规则配置JSON失败", e);
    }
  }

  /**
   * 解析规则配置JSON对象，提取所有dataTagId并去重
   *
   * @param ruleConfigJson 规则配置JSON对象
   * @return 去重后的dataTagId列表
   */
  public static List<String> extractDataTagIds(JSONObject ruleConfigJson) {
    if (ruleConfigJson == null) {
      return new ArrayList<>();
    }

    Set<String> dataTagIdSet = new HashSet<>();
    extractDataTagIdsRecursive(ruleConfigJson, dataTagIdSet);
    return new ArrayList<>(dataTagIdSet);
  }

  /**
   * 递归提取dataTagId
   *
   * @param jsonObject 当前处理的JSON对象
   * @param dataTagIdSet 用于收集dataTagId的Set集合
   */
  private static void extractDataTagIdsRecursive(JSONObject jsonObject, Set<String> dataTagIdSet) {
    if (jsonObject == null) {
      return;
    }

    // 检查当前对象的itemType
    String itemType = jsonObject.getString("itemType");

    if ("rule".equals(itemType)) {
      // 如果是规则项，提取ruleConfig中的dataTagIdList
      JSONObject ruleConfig = jsonObject.getJSONObject("ruleConfig");
      if (ruleConfig != null) {
        JSONArray dataTagIdList = ruleConfig.getJSONArray("dataTagIdList");
        if (dataTagIdList != null && !dataTagIdList.isEmpty()) {
          for (int i = 0; i < dataTagIdList.size(); i++) {
            String dataTagId = dataTagIdList.getString(i);
            if (StringUtils.hasText(dataTagId)) {
              dataTagIdSet.add(dataTagId);
            }
          }
        }
      }
    } else if ("group".equals(itemType)) {
      // 如果是组项，递归处理subItemList
      JSONArray subItemList = jsonObject.getJSONArray("subItemList");
      if (subItemList != null && !subItemList.isEmpty()) {
        for (int i = 0; i < subItemList.size(); i++) {
          JSONObject subItem = subItemList.getJSONObject(i);
          extractDataTagIdsRecursive(subItem, dataTagIdSet);
        }
      }
    }
  }

  /**
   * 解析规则配置并按操作符分组提取dataTagId
   *
   * @param ruleConfigJson 规则配置JSON字符串
   * @return 按操作符分组的dataTagId映射
   */
  public static Map<String, List<String>> extractDataTagIdsByOperator(String ruleConfigJson) {
    if (!StringUtils.hasText(ruleConfigJson)) {
      return new HashMap<>();
    }

    try {
      JSONObject rootConfig = JSON.parseObject(ruleConfigJson);
      Map<String, Set<String>> operatorDataTagMap = new HashMap<>();
      extractDataTagIdsByOperatorRecursive(rootConfig, operatorDataTagMap);

      // 转换Set为List并返回
      return operatorDataTagMap.entrySet().stream()
          .collect(Collectors.toMap(
              Map.Entry::getKey,
              entry -> new ArrayList<>(entry.getValue())
          ));
    } catch (Exception e) {
      throw new RuntimeException("解析规则配置JSON失败", e);
    }
  }

  /**
   * 递归按操作符提取dataTagId
   */
  private static void extractDataTagIdsByOperatorRecursive(JSONObject jsonObject, Map<String, Set<String>> operatorDataTagMap) {
    if (jsonObject == null) {
      return;
    }

    String itemType = jsonObject.getString("itemType");
    String operate = jsonObject.getString("operate");

    if ("rule".equals(itemType)) {
      // 提取dataTagId并按操作符分组
      JSONObject ruleConfig = jsonObject.getJSONObject("ruleConfig");
      if (ruleConfig != null) {
        JSONArray dataTagIdList = ruleConfig.getJSONArray("dataTagIdList");
        if (dataTagIdList != null && !dataTagIdList.isEmpty()) {
          String operatorKey = StringUtils.hasText(operate) ? operate : "default";
          operatorDataTagMap.computeIfAbsent(operatorKey, k -> new HashSet<>());

          for (int i = 0; i < dataTagIdList.size(); i++) {
            String dataTagId = dataTagIdList.getString(i);
            if (StringUtils.hasText(dataTagId)) {
              operatorDataTagMap.get(operatorKey).add(dataTagId);
            }
          }
        }
      }
    } else if ("group".equals(itemType)) {
      // 递归处理子项
      JSONArray subItemList = jsonObject.getJSONArray("subItemList");
      if (subItemList != null && !subItemList.isEmpty()) {
        for (int i = 0; i < subItemList.size(); i++) {
          JSONObject subItem = subItemList.getJSONObject(i);
          extractDataTagIdsByOperatorRecursive(subItem, operatorDataTagMap);
        }
      }
    }
  }

  /**
   * 获取规则配置的统计信息
   *
   * @param ruleConfigJson 规则配置JSON字符串
   * @return 统计信息
   */
  public static RuleConfigStatistics getStatistics(String ruleConfigJson) {
    if (!StringUtils.hasText(ruleConfigJson)) {
      return new RuleConfigStatistics();
    }

    try {
      JSONObject rootConfig = JSON.parseObject(ruleConfigJson);
      RuleConfigStatistics statistics = new RuleConfigStatistics();
      collectStatistics(rootConfig, statistics);
      return statistics;
    } catch (Exception e) {
      throw new RuntimeException("解析规则配置JSON失败", e);
    }
  }

  /**
   * 递归收集统计信息
   */
  private static void collectStatistics(JSONObject jsonObject, RuleConfigStatistics statistics) {
    if (jsonObject == null) {
      return;
    }

    String itemType = jsonObject.getString("itemType");

    if ("rule".equals(itemType)) {
      statistics.incrementRuleCount();
      JSONObject ruleConfig = jsonObject.getJSONObject("ruleConfig");
      if (ruleConfig != null) {
        JSONArray dataTagIdList = ruleConfig.getJSONArray("dataTagIdList");
        if (dataTagIdList != null) {
          statistics.addDataTagCount(dataTagIdList.size());
        }
      }
    } else if ("group".equals(itemType)) {
      statistics.incrementGroupCount();
      JSONArray subItemList = jsonObject.getJSONArray("subItemList");
      if (subItemList != null && !subItemList.isEmpty()) {
        for (int i = 0; i < subItemList.size(); i++) {
          JSONObject subItem = subItemList.getJSONObject(i);
          collectStatistics(subItem, statistics);
        }
      }
    }
  }

  /**
   * 规则配置统计信息类
   */
  public static class RuleConfigStatistics {
    private int ruleCount = 0;
    private int groupCount = 0;
    private int totalDataTagCount = 0;

    public void incrementRuleCount() {
      this.ruleCount++;
    }

    public void incrementGroupCount() {
      this.groupCount++;
    }

    public void addDataTagCount(int count) {
      this.totalDataTagCount += count;
    }

    // Getters
    public int getRuleCount() { return ruleCount; }
    public int getGroupCount() { return groupCount; }
    public int getTotalDataTagCount() { return totalDataTagCount; }

    @Override
    public String toString() {
      return String.format("规则数量: %d, 组数量: %d, 数据标签总数: %d",
          ruleCount, groupCount, totalDataTagCount);
    }
  }

}
