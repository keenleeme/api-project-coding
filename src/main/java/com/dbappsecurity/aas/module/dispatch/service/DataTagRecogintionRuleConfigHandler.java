package com.dbappsecurity.aas.module.dispatch.service;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据标签规则处理器
 *
 * @author stream.shen
 * @ClassName DataTagRecogintionRuleConfigHandler.java
 * @createTime 2023/1/10 19:51:00
 */
@Slf4j
public class DataTagRecogintionRuleConfigHandler extends StdConverter<String, List<JSONObject>> {

  @Override
  public List<JSONObject> convert(String s) {
    try {
      Map<String, JSONObject> map = JSONObject.parseObject(s, Map.class);
      return CollectionUtil.newArrayList(map.values());
    } catch (Exception e) {
      log.error("数据标签规则转化异常，默认返回空集合，原始数据为：{}", s);
      return CollectionUtil.empty(List.class);
    }
  }
}
