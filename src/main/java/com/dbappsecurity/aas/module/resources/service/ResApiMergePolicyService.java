package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergePolicy;
import com.dbappsecurity.aas.module.resources.entity.enums.ResApiMergePolicyClassEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergePolicyMapper;
import com.dbappsecurity.aas.utils.RedisUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * API自动合并策略配置表 服务类
 *
 * @author zhen.li
 * @createTime 2023/07/03 09:45:00
 */
@Slf4j
@Service
public class ResApiMergePolicyService extends ServiceImpl<ResApiMergePolicyMapper, ResApiMergePolicy> {

  private final RedisUtil redisUtil;
  private final LazyFunLoader<List<ResApiMergePolicy>> resApiMergePoliciesLoader = LazyFunLoader.on(this::getResApiMergePolicyList);

  public ResApiMergePolicyService(RedisUtil redisUtil) {
    this.redisUtil = redisUtil;
  }

  /**
   * API合并分段Redis-key前缀
   **/
  private static final String REDIS_KEY_PREFIX = "aas:apiMerge:pathSegments:";

  /**
   * 本地缓存，减少Redis访问，默认存储10万条，假设单个分段平均长度20，内存占用15M
   */
  private final Cache<String, Boolean> localMatchCache = Caffeine.newBuilder()
      .maximumSize(100_000)
      .expireAfterWrite(1, TimeUnit.HOURS)
      .build();

  /**
   * 获取所有的API合并策略
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApiMergePolicy>
   *
   * @author zhen.li
   * @date 2023/7/5 14:34
   */
  public List<ResApiMergePolicy> getResApiMergePolicyList() {
    return new LambdaQueryChainWrapper<>(this.baseMapper).eq(ResApiMergePolicy::getApiMergePolicyStatus,
        StatusEnum.ENABLE).list();
  }

  /**
   * 获取API分段路径规则匹配结果
   *
   * @param pathSegment API分段路径
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/7/5 14:33
   */
  public boolean getApiPathSegmentMatchResult(String pathSegment) {
    // 1、先查询本地缓存
    Boolean localResult = localMatchCache.getIfPresent(pathSegment);
    if (localResult != null) {
      return localResult;
    }

    // 2、判断该分段是否已匹配过，从Redis缓存中获取匹配结果
    String key = REDIS_KEY_PREFIX + pathSegment;
    Object result = redisUtil.get(key);
    if (ObjectUtil.isNotNull(result)) {
      boolean boolResult = (Boolean) result;
      localMatchCache.put(pathSegment, boolResult);
      return boolResult;
    }

    // 3、利用API合并策略对分段进行规则匹配，得出匹配结果，并存入缓存
    boolean matchResult = this.matchResApiMergePolicy(pathSegment);
    redisUtil.set(key, matchResult);
    localMatchCache.put(pathSegment, matchResult);
    return matchResult;
  }

  /**
   * 对API分段路径进行策略匹配
   *
   * @param pathSegment API分段路径
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/7/5 14:32
   */
  private boolean matchResApiMergePolicy(String pathSegment) {
    try {
      for (ResApiMergePolicy policy : this.resApiMergePoliciesLoader.get()) {
        String apiMergePolicyConfig = policy.getApiMergePolicyConfig();
        JSONObject policyJson = JSONObject.parseObject(apiMergePolicyConfig);
        // 策略匹配类型
        String policyClass = policyJson.getString("policy_class");
        // 策略匹配配置详情
        JSONObject policyConfig = policyJson.getJSONObject("policy_config");
        // 如果该策略的配置类型为正则表达式，通过正则匹配
        if (ResApiMergePolicyClassEnum.REGEX.getValue().equals(policyClass)) {
          String regexExp = policyConfig.getString("expression");
          // 正则表达式匹配结果，如果匹配成功直接返回
          boolean matchRes = Pattern.compile(regexExp).matcher(pathSegment).matches();
          if (matchRes) {
            return true;
          }
          continue;
        }
        // 如果该策略的配置类型为关键字，通过关键字匹配
        if (ResApiMergePolicyClassEnum.KEYWORD.getValue().equals(policyClass)) {
          // 关键字
          String keywordName = policyConfig.getString("keyword_name");
          // 是否包含关键字 true 包含 false 排除
          Boolean keywordIncluded = policyConfig.getBoolean("keyword_included");
          // 关键字匹配结果，如果匹配成功直接返回
          boolean matchRes = (keywordIncluded == pathSegment.contains(keywordName));
          if (matchRes) {
            return true;
          }
        }
      }
    } catch (Exception e) {
      log.error("对该分段：{} 进行规则匹配异常：{}", pathSegment, e);
      return false;
    }
    return false;
  }

}
