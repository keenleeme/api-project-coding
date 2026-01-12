package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author stream.shen
 * @ClassName AppIds2QueryConditionV2Converter.java
 * @createTime 2025/8/5 13:59:00
 */
public class AppIds2QueryConditionV2Converter extends StdConverter<String, List<AppIdQueryCondition>> {

  private static volatile AppIds2QueryConditionV2Converter instance;

  private static ResAppMapper resAppMapper;

  public AppIds2QueryConditionV2Converter() {
    if (resAppMapper == null) {
      resAppMapper = SpringUtil.getBean("resAppMapper", ResAppMapper.class);
    }
  }

  @Override
  public List<AppIdQueryCondition> convert(String appIds) {
    if(CharSequenceUtil.isNotBlank(appIds)){
      ResAppMapper resAppMapper = SpringUtil.getBean("resAppMapper",ResAppMapper.class);
      List<ResApp> resAppList = new LambdaQueryChainWrapper<>(resAppMapper)
          .select(ResApp::getAppIpPort,ResApp::getAppId,ResApp::getLastActiveTime)
          .in(ResApp::getAppId,CharSequenceUtil.split(appIds, StrPool.COMMA,0,true,true))
          .list();
      if(CollectionUtil.isNotEmpty(resAppList)){
        return resAppList.stream().map(ResApp::getAppIdQueryCondition).toList();
      }else {
        List<AppIdQueryCondition> appIdQueryConditions = new ArrayList<>();
        appIdQueryConditions.add(new AppIdQueryCondition());
        return appIdQueryConditions;
      }
    }else {
      return CollectionUtil.empty(List.class);
    }
  }
  public static AppIds2QueryConditionV2Converter getInstance(){
    if (instance == null) {
      synchronized (ApiIds2PathSegmentsConverter.class) {
        if (instance == null) {
          instance = new AppIds2QueryConditionV2Converter();
        }
        return instance;
      }
    }
    return instance;
  }


}
