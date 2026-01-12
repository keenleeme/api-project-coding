package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * AppIds转换为用于数据库查询的字符串 转换器
 *
 * @author stream.shen
 * @ClassName AppIds2QueryConditionConverter.java
 * @createTime 2022/8/19 16:57:00
 */
@Slf4j
public class AppIds2QueryConditionConverter extends StdConverter<String, List<AppIpPortQueryCondition>> {

  private static volatile AppIds2QueryConditionConverter instance;

  private static ResAppMapper resAppMapper;

  public AppIds2QueryConditionConverter() {
    if (resAppMapper == null) {
      resAppMapper = SpringUtil.getBean("resAppMapper", ResAppMapper.class);
    }
  }

  @Override
  public List<AppIpPortQueryCondition> convert(String appId) {
    if(CharSequenceUtil.isNotBlank(appId)){
      ResAppMapper resAppMapper = SpringUtil.getBean("resAppMapper",ResAppMapper.class);
      List<ResApp> resAppList = new LambdaQueryChainWrapper<>(resAppMapper)
          .select(ResApp::getAppIpPort)
          .in(ResApp::getAppId,CharSequenceUtil.split(appId, StrPool.COMMA,0,true,true))
          .list();
      if(CollectionUtil.isNotEmpty(resAppList)){
        return resAppList.stream().flatMap(el->el.getAppIpPortQueryCondition().stream()).collect(Collectors.toList());
      }else {
        List<AppIpPortQueryCondition> appIdQueryConditionList = new ArrayList<>();
        appIdQueryConditionList.add(new AppIpPortQueryCondition());
        return appIdQueryConditionList;
      }
    }else {
      return CollectionUtil.empty(List.class);
    }
  }

  public static AppIds2QueryConditionConverter getInstance(){
    if (instance == null) {
      synchronized (ApiIds2PathSegmentsConverter.class) {
        if (instance == null) {
          instance = new AppIds2QueryConditionConverter();
        }
        return instance;
      }
    }
    return instance;
  }

}
