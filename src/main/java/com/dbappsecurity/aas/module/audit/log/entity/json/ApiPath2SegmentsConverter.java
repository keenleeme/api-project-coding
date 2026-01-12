package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * ApiPath转换为用于数据库查询的字符串 转换器
 *
 * @author stream.shen
 * @ClassName ApiIds2PathSegmentsConverter.java
 * @createTime 2022/8/19 16:57:00
 */
@Slf4j
public class ApiPath2SegmentsConverter extends StdConverter<String, ApiPathQueryCondition> {

  @Override
  public ApiPathQueryCondition convert(String value) {
    value = CharSequenceUtil.trim(value);
    if (CharSequenceUtil.isBlank(value)) {
      //接收到空字符串无效条件
      log.debug("apiPath为空字符串，返回null");
      return null;
    }
    try {
      if(CharSequenceUtil.equals(value,StringPool.SLASH)){
        return new ApiPathQueryCondition()
            .setApiPathSegments("{}")
            .setApiPthLength(0);
      }else {
        List<String> apiSegments = CharSequenceUtil.split(CharSequenceUtil.removePrefix(value,StringPool.SLASH),StringPool.SLASH);
        Map<String, String> map = new HashMap<>();

        for (int i = 0; i < apiSegments.size(); i++) {
          if(!CharSequenceUtil.isSurround(apiSegments.get(i),StringPool.LEFT_BRACE,StringPool.RIGHT_BRACE)){
            map.put(String.valueOf(i),apiSegments.get(i));
          }
        }
        return new ApiPathQueryCondition()
            .setApiPathSegments(JSON.toJSONString(map))
            .setApiPthLength(apiSegments.size());
      }
    } catch (Exception e) {
      log.debug("apiPath转换为数据库查询条件对象异常，apiPath-{}", value, e);
      return null;
    }
  }

}
