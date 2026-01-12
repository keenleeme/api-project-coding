package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeRecordLog;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.json.ApiPathSegmentsTypeHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * ApiIds转换为用于数据库查询的字符串 转换器
 * <br>
 * 通过{@link ResApi#getApiParamConfig()}和{@link ResApi#getApiPathSegments()}获取api中不变的部分json字符串，
 * 如果{@link ResApi#getApiPathSegments()}没有配置则不进行提取直接返回{@link ResApi#getApiParamConfig()}。 多个apiId的转换结果用|~&~|隔开
 *
 * @author stream.shen
 * @ClassName ApiIds2PathSegmentsConverter.java
 * @createTime 2022/8/19 16:57:00
 */
@Slf4j
public class ApiIds2PathSegmentsConverter extends StdConverter<String, List<ApiPathQueryCondition>> {

  private static volatile ApiIds2PathSegmentsConverter instance;
  private final ResApiMapper resApiMapper;
  private final ResUrlMapper resUrlMapper;
  private final ResAppMapper resAppMapper;
  private final ApiPathSegmentsTypeHandler apiPathSegmentsTypeHandler;

  public ApiIds2PathSegmentsConverter() {
    resApiMapper = SpringUtil.getBean("resApiMapper", ResApiMapper.class);
    resUrlMapper = SpringUtil.getBean("resUrlMapper", ResUrlMapper.class);
    resAppMapper = SpringUtil.getBean("resAppMapper", ResAppMapper.class);
    apiPathSegmentsTypeHandler = new ApiPathSegmentsTypeHandler();
  }

  @Override
  public List<ApiPathQueryCondition> convert(String value) {
    List<String> apiIds = CharSequenceUtil.split(value, StringPool.COMMA, 0, true, true);
    if (CollectionUtil.isEmpty(apiIds)) {
      //接收到空字符串无效条件
      log.debug("接收到空字符串无效条件，返回null");
      return CollectionUtil.empty(List.class);
    }
    // 判断是否为API审计日志，默认为1，即API审计日志
    int isApiAudit = 1;
    List<ResApi> resApiList = new ArrayList<>();
    for (String apiId : apiIds) {
      ResApi resApi = resApiMapper.selectById(apiId);
      if (ObjectUtil.isNotNull(resApi)) {
        resApiList.add(resApi);
        continue;
      }
      ResUrl resUrl = resUrlMapper.selectById(apiId);
      if (ObjectUtil.isNotNull(resUrl)) {
        ResApi resApi1 = ResApi.buildResApi(resUrl);
        resApiList.add(resApi1);
        isApiAudit = 0;
      }
    }
    List<ApiPathQueryCondition> apiPathQueryConditionList = new ArrayList<>();
    if (CollectionUtil.isEmpty(resApiList)) {
      ApiPathQueryCondition apiPathQueryCondition = new ApiPathQueryCondition().setIsApiAudit(-1);
      apiPathQueryConditionList.add(apiPathQueryCondition);
      return apiPathQueryConditionList;
    }
    for (ResApi resApi : resApiList) {
      try {
        ApiPathQueryCondition apiPathQueryCondition = new ApiPathQueryCondition();
        // 获取被合并的API资源ID
        List<String> apiIdList = ResApi.getApiIds(resApi.getApiId());
        apiPathQueryCondition.setResIds(apiIdList);
        Map<String, String> map = apiPathSegmentsTypeHandler.dealApiPathSegmentsWithApiParamConfigReturnMap(
            resApi.getApiPathSegments(), resApi.getApiParamConfig());
        apiPathQueryCondition.setApiPathSegments(JSON.toJSONString(map));
        apiPathQueryCondition.setHttpMethod(resApi.getApiMethod());
        apiPathQueryCondition.setApiPthLength(resApi.getApiPathSegments().size());
        apiPathQueryCondition.setIsApiAudit(isApiAudit);

        if (ObjectUtil.isNotNull(resApi.getAppId())) {
          ResApp resApp = resAppMapper.selectById(resApi.getAppId());
          if (ObjectUtil.isNotNull(resApp)) {
            apiPathQueryCondition.setAppIdQueryCondition(resApp.getAppIdQueryCondition());
          } else {
            // 从应用合并记录表中，找到当前appId对应的合并后的appId
            ResAppMergeRecordLogMapper resAppMergeRecordLogMapper = SpringUtil.getBean(ResAppMergeRecordLogMapper.class);
            List<ResAppMergeRecordLog> resAppMergeRecordLogs = new LambdaQueryChainWrapper<>(resAppMergeRecordLogMapper)
                .eq(ResAppMergeRecordLog::getSrcAppId, resApi.getAppId())
                .list();
            if (CollectionUtil.isNotEmpty(resAppMergeRecordLogs)) {
              ResAppMergeRecordLog appMergeRecordLog = resAppMergeRecordLogs.getFirst();
              ResApp targetAppId = resAppMapper.selectById(appMergeRecordLog.getTargetAppId());
              if (ObjectUtil.isNotNull(targetAppId)) {
                apiPathQueryCondition.setAppIdQueryCondition(resApp.getAppIdQueryCondition());
              }
            } else {
              log.debug("数据库查询不到对应的应用资源，appId-{}", resApi.getAppId());
            }
          }
        } else {
          log.debug("API资源没有对应的应用资源主键ID，apiId-{}", resApi.getApiId());
        }
        apiPathQueryConditionList.add(apiPathQueryCondition);
      } catch (Exception e) {
        log.debug("apiId 转换为数据库查询条件对象异常，appId-{},apiId-{},apiPathSegments-{},apiParamConfig-{}", resApi.getAppId(),
            resApi.getApiId(), resApi.getApiPathSegments(), resApi.getApiParamConfig(), e);
      }
    }
    return apiPathQueryConditionList;
  }

  public static ApiIds2PathSegmentsConverter getInstance() {
    if (instance == null) {
      synchronized (ApiIds2PathSegmentsConverter.class) {
        if (instance == null) {
          instance = new ApiIds2PathSegmentsConverter();
        }
        return instance;
      }
    }
    return instance;
  }
}
