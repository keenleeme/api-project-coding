package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * UrlIds转换为用于数据库查询的字符串 转换器
 *
 * @author zhen.li
 * @ClassName UrlIds2PathSegmentsConverter.java
 * @createTime 2024/1/24 15:06:00
 */
@Slf4j
public class UrlIds2PathSegmentsConverter extends StdConverter<String, List<ApiPathQueryCondition>> {

  private static volatile UrlIds2PathSegmentsConverter instance;
  private final ResUrlMapper resUrlMapper;
  private final ResAppMapper resAppMapper;
  private final ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler;

  public UrlIds2PathSegmentsConverter() {
    resUrlMapper = SpringUtil.getBean("resUrlMapper", ResUrlMapper.class);
    resAppMapper = SpringUtil.getBean("resAppMapper", ResAppMapper.class);
    apiPathSegmentsTypeHandler = new ApiPathSegmentsTypeHandler();
  }

  @Override
  public List<ApiPathQueryCondition> convert(String value) {
    List<String> urlIds = CharSequenceUtil.split(value, StringPool.COMMA, 0, true, true);
    if (CollUtil.isEmpty(urlIds)) {
      //接收到空字符串无效条件
      log.debug("接收到空字符串无效条件，返回null");
      return CollUtil.empty(List.class);
    }
    List<ResUrl> resUrlList = resUrlMapper.selectByIds(urlIds);
    List<ApiPathQueryCondition> apiPathQueryConditionList = new ArrayList<>(resUrlList.size());
    if (CollUtil.isEmpty(resUrlList)) {
      apiPathQueryConditionList.add(new ApiPathQueryCondition());
      return apiPathQueryConditionList;
    }
    for (ResUrl resUrl : resUrlList) {
      try {
        ApiPathQueryCondition apiPathQueryCondition = new ApiPathQueryCondition();
        // 获取ur资源ID集合
        apiPathQueryCondition.setResIds(CollUtil.toList(resUrl.getUrlId()));
        Map<String, String> map = apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnMap(
            resUrl.getApiPathSegments(), resUrl.getApiParamConfig());
        apiPathQueryCondition.setApiPathSegments(JSON.toJSONString(map));
        apiPathQueryCondition.setHttpMethod(resUrl.getHttpMethod());
        apiPathQueryCondition.setApiPthLength(resUrl.getApiPathSegments().size());

        if (ObjectUtil.isNotNull(resUrl.getAppId())) {
          ResApp resApp = resAppMapper.selectById(resUrl.getAppId());
          if (ObjectUtil.isNotNull(resApp)) {
            apiPathQueryCondition.setAppIdQueryCondition(resApp.getAppIdQueryCondition());
          } else {
            log.debug("数据库查询不到对应的应用资源，appId-{}", resUrl.getAppId());
          }
        } else {
          log.debug("URL资源没有对应的应用资源主键ID，urlId-{}", resUrl.getUrlId());
        }
        apiPathQueryConditionList.add(apiPathQueryCondition);
      } catch (Exception e) {
        log.debug("urlId 转换为数据库查询条件对象异常，appId-{},apiId-{},apiPathSegments-{},apiParamConfig-{}",
            resUrl.getAppId(), resUrl.getUrlId(), resUrl.getApiPathSegments(), resUrl.getApiParamConfig(), e);
      }
    }
    return apiPathQueryConditionList;
  }

  public static UrlIds2PathSegmentsConverter getInstance() {
    if (instance == null) {
      synchronized (UrlIds2PathSegmentsConverter.class) {
        if (instance == null) {
          instance = new UrlIds2PathSegmentsConverter();
        }
        return instance;
      }
    }
    return instance;
  }
}
