package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeLogMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeTemplateMapper;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.springframework.stereotype.Service;

/**
 *
 * API合并日志记录表 服务类
 *
 *
 * @author zhen.li

 * @createTime 2023/07/03 09:45:00
 */
@Service
public class ResApiMergeLogService extends ServiceImpl<ResApiMergeLogMapper, ResApiMergeLog> {

  private final ResApiMergeTemplateMapper resApiMergeTemplateMapper;

  public ResApiMergeLogService(ResApiMergeTemplateMapper resApiMergeTemplateMapper) {
    this.resApiMergeTemplateMapper = resApiMergeTemplateMapper;
  }

  /**
   * 保存API合并日志
   *
   * @param mergedToApi	合并后的API资源
   * @param mergedFromApiIds 合并前的API资源ID列表
   *
   * @author zhen.li
   * @date 2025/11/17 15:26
  */
  public void saveResApiMergeLog(ResApi mergedToApi, List<ResApi> mergedFromApiIds) {
    // 保存API合并模板
    // 生成API路径分段模板
    Map<String, String> apiPathSegments = mergedToApi.getApiPathSegments();
    List<ApiParamConfig> apiParamConfig = mergedToApi.getApiParamConfig();
    Map<String, String> apiPathSegmentsTemplate = new HashMap<>();
    if (CollUtil.isNotEmpty(apiParamConfig)) {
      List<Integer> indexList = apiParamConfig.stream().map(ApiParamConfig::getApiParamIndex).toList();
      for (Entry<String, String> entry : apiPathSegments.entrySet()) {
        if (!indexList.contains(Integer.valueOf(entry.getKey()))) {
          apiPathSegmentsTemplate.put(entry.getKey(), entry.getValue());
        }
      }
    }
    ResApiMergeTemplate resApiMergeTemplate = new ResApiMergeTemplate()
        .setApiId(mergedToApi.getApiId())
        .setAppId(mergedToApi.getAppId())
        .setApiMethod(mergedToApi.getApiMethod())
        .setApiPath(mergedToApi.getApiPath())
        .setApiPathSegments(JSON.toJSONString(apiPathSegments))
        .setApiPathSegmentsLength(apiPathSegments.size())
        .setApiPathSegmentsTemplate(JSON.toJSONString(apiPathSegmentsTemplate))
        .setApiParamConfig(CollUtil.isEmpty(apiParamConfig) ? "[]" : JSON.toJSONString(apiParamConfig));
    this.resApiMergeTemplateMapper.insert(resApiMergeTemplate);

    List<ResApiMergeLog> resApiMergeLogList = new LinkedList<>();
    mergedFromApiIds.forEach(api -> {
      ResApiMergeLog resApiMergeLog = new ResApiMergeLog()
          .setApiMergeTemplateId(resApiMergeTemplate.getApiMergeTemplateId())
          .setTargetApiId(mergedToApi.getApiId())
          .setSrcApiId(api.getApiId())
          .setApiPath(api.getApiPath())
          .setApiPathSegments(JSONUtil.toJsonStr(api.getApiPathSegments()));
      resApiMergeLogList.add(resApiMergeLog);
    });

    this.baseMapper.insert(resApiMergeLogList);
  }

}
