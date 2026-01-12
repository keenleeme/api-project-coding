package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dbappsecurity.aas.module.resources.entity.ApiAutoMergeConfig;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplateBO;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * API自动合并服务
 *
 * @author zhen.li
 * @ClassName ApiAutoMergeService.java
 * @createTime 2023/6/29 19:38:00
 */
@Slf4j
@Service
public class ApiAutoMergeService {

  private final SystemConfigService systemConfigService;
  private final ResApiService resApiService;
  private final ResApiMergeTemplateService resApiMergeTemplateService;
  private final ResApiMergeLogService resApiMergeLogService;
  private final ResApiMergePolicyService resApiMergePolicyService;

  public ApiAutoMergeService(SystemConfigService systemConfigService, ResApiService resApiService,
      ResApiMergeTemplateService resApiMergeTemplateService, ResApiMergeLogService resApiMergeLogService,
      ResApiMergePolicyService resApiMergePolicyService) {
    this.systemConfigService = systemConfigService;
    this.resApiService = resApiService;
    this.resApiMergeTemplateService = resApiMergeTemplateService;
    this.resApiMergeLogService = resApiMergeLogService;
    this.resApiMergePolicyService = resApiMergePolicyService;
  }

  /**
   * 获取API自动合并配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ApiAutoMergeConfig
   *
   * @author zhen.li
   * @date 2023/6/29 19:40
   */
  public ApiAutoMergeConfig getApiAutoMergeConfig() {
    return systemConfigService.getConfigBean(ApiAutoMergeConfig.class);
  }

  /**
   * 更新API自动合并配置
   *
   * @param apiAutoMergeConfig API自动合并配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ApiAutoMergeConfig
   *
   * @author zhen.li
   * @date 2023/6/29 19:41
   */
  public ApiAutoMergeConfig updateApiAutoMergeConfig(ApiAutoMergeConfig apiAutoMergeConfig) {
    return systemConfigService.updateByConfigBean(apiAutoMergeConfig);
  }

  /**
   * 根据API自动合并阈值获取应用ID分组
   *
   * @param apiAutoMergeThreshold API自动合并阈值
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/7/4 10:19
   */
  public List<String> getAppIdListByThreshold(Long apiAutoMergeThreshold) {
    return resApiService.getBaseMapper().findAppIdListByGroup(apiAutoMergeThreshold);
  }

  /**
   * 获取API合并模板数据集合（游标分页）
   *
   * @param hasApiParamConfig API参数配置是否为空参数
   * @param appId             应用ID
   * @param maxApiId         上一次查询的最后一个API ID
   * @param pageSize             每页大小
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate>
   *
   * @author zhen.l
   * @date 2023/7/4 10:20
   */
  public List<ResApiMergeTemplate> getResApiMergeTemplatesByCursor(boolean hasApiParamConfig, String appId, Long maxApiId, int pageSize) {
    return resApiService.getBaseMapper().findResApiListWithApiParamConfigByCursor(hasApiParamConfig, appId, maxApiId, pageSize);
  }

  /**
   * 处理API合并逻辑
   *
   * @param template API合并模板
   *
   * @return java.lang.Integer
   *
   * @author zhen.li
   * @date 2023/7/4 14:53
   */
  public Integer handleApiMergeByTemplate(ResApiMergeTemplateBO template) {
    // 查询当前配置下所有可以合并的数据
    List<ResApi> targetResApiList = resApiService.getBaseMapper()
        .findAllResApiByPathSegmentsAppId(template.getApiPathSegmentsTemplate(),
            template.getApiPathSegmentsLength(),
            template.getApiMethod(),
            template.getAppId(), template.getApiId());
    // 合并数据
    ResApi srcResApi = resApiService.getById(template.getApiId());
    if (Objects.isNull(srcResApi)) {
      log.warn("API资源ID：{} 对应的API资源不存在，合并结束", template.getApiId());
      return 0;
    }
    // 处理需要合并的API资源
    log.info("根据API合并模板：{}，处理需要合并的API资源，共{}条", template.getApiPath(), targetResApiList.size());
    List<ResApi> needMergeApiList = this.handleTargetResApiByTemplate(targetResApiList, template);
    log.info("根据API合并模板：{}，真正需要合并的API资源，共{}条", template.getApiPath(), needMergeApiList.size());

    // 先更新API数据 apiPath 和 apiParamConfig 字段
    srcResApi.setApiParamConfig(JSONArray.parseArray(template.getApiParamConfig(), ApiParamConfig.class));
    srcResApi.setApiPath(template.getApiPath());
    // 根据 appId + apiPath + apiMethod 查询是否已经存在相同的API资源
    // 如果存在，则合并API资源，否则更新API资源
    QueryWrapper<ResApi> queryWrapper = new QueryWrapper<ResApi>()
        .eq(ResApi.API_METHOD, srcResApi.getApiMethod())
        .eq("md5(" + ResApi.API_PATH + ")", DigestUtil.md5Hex(srcResApi.getApiPath()))
        .eq(ResApi.APP_ID, srcResApi.getAppId())
        .last("LIMIT 1");
    ResApi existedResApi = this.resApiService.getOne(queryWrapper, false);
    if (Objects.nonNull(existedResApi)) {
      log.info("根据appId + apiPath + apiMethod: {} 查询已经存在相同的API资源，则直接合并",
          srcResApi.getAppId() + "-" +  srcResApi.getApiPath() + "-" + srcResApi.getApiMethod());
      // 合并API资源
      needMergeApiList.add(srcResApi);
      needMergeApiList = needMergeApiList.stream().filter(el-> !CharSequenceUtil.equals(el.getApiId(),existedResApi.getApiId())).collect(
          Collectors.toList());
      return this.resApiService.mergeApiResFromDataBase(existedResApi, needMergeApiList);
    } else {
      // 更新API参数信息掩码，防止-1一直没办法匹配
      srcResApi.updateApiMaskAndHash();
      resApiService.updateById(srcResApi);
    }

    // API 单次合并阈值，当需要被合并的API数量过大时，需要分批次合并
    int singleApiMergeThreshold = 10_000;
    List<List<ResApi>> apiMergeList  = CollUtil.split(needMergeApiList, singleApiMergeThreshold);
    Integer totalApiMergeCount = 0;
    // API合并模板入库
    resApiMergeTemplateService.save(template);
    for (List<ResApi> resApiList : apiMergeList) {
      Integer apiMergeCount = resApiService.mergeApiResFromDataBase(srcResApi, resApiList);
      // API合并模板入库 和 API合并日志记录入库
      this.saveApiMergeLog(template.getApiMergeTemplateId(), template.getApiId(), resApiList);
      totalApiMergeCount += apiMergeCount;
    }
    return totalApiMergeCount;
  }

  /**
   * 处理需要合并的API资源集合
   *
   * @param targetResApiList 需要合并的API集合
   * @param template         API合并模板
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author zhen.li
   * @date 2025/1/23 15:58
  */
  private List<ResApi> handleTargetResApiByTemplate(List<ResApi> targetResApiList, ResApiMergeTemplateBO template) {
    // 当需要合并的目标API集合时，直接返回
    if (CollUtil.isEmpty(targetResApiList)) {
      return new ArrayList<>();
    }
    // 参数化格式
    String apiParamConfig = template.getApiParamConfig();
    List<ApiParamConfig> apiParamConfigList = JSONObject.parseArray(apiParamConfig, ApiParamConfig.class);
    List<ResApi> resApiList = new ArrayList<>();
    // 遍历集合，判断需要合并API中的指定索引的分段是否满足匹配规则
    for (ResApi resApi : targetResApiList) {
      Map<String, String> apiPathSegments = resApi.getApiPathSegments();
      boolean needMerge = true;
      for (ApiParamConfig paramConfig : apiParamConfigList) {
        Integer apiParamIndex = paramConfig.getApiParamIndex();
        if (apiParamIndex < apiPathSegments.size()) {
          String apiParamValue = apiPathSegments.get(String.valueOf(apiParamIndex));
          boolean matchResult = resApiMergePolicyService.getApiPathSegmentMatchResult(apiParamValue);
          if (!matchResult) {
            needMerge = false;
            break;
          }
        }
      }
      if (needMerge) {
        resApiList.add(resApi);
      }
    }
    return resApiList;
  }

  /**
   * API合并日志记录入库
   *
   * @param apiMergeTemplateId API合并模板ID
   * @param targetApiId 合并后的API资源ID
   * @param mergedResApiList   需要被合并的API集合
   *
   * @author zhen.li
   * @date 2023/7/4 14:52
   */
  public void saveApiMergeLog(String apiMergeTemplateId, String targetApiId, List<ResApi> mergedResApiList) {
    // API合并日志记录入库 批量处理
    List<ResApiMergeLog> resApiMergeLogList = new LinkedList<>();
    mergedResApiList.forEach(api -> {
      ResApiMergeLog resApiMergeLog = new ResApiMergeLog()
          .setApiMergeTemplateId(apiMergeTemplateId)
          .setTargetApiId(targetApiId)
          .setSrcApiId(api.getApiId())
          .setApiPath(api.getApiPath())
          .setApiPathSegments(JSONUtil.toJsonStr(api.getApiPathSegments()));
      resApiMergeLogList.add(resApiMergeLog);
    });

    resApiMergeLogService.saveBatch(resApiMergeLogList);
  }

}
