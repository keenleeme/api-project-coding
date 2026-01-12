package com.dbappsecurity.aas.module.resources.collect.app;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig;
import com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionService;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashMetaData;
import com.dbappsecurity.aas.utils.NetIpUtil;
import com.dbappsecurity.aas.utils.StringToLongUtil;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 应用HashKey匹配器 负责根据日志事件生成hashKey并匹配应用
 */
@Slf4j
@Component
public class AppHashKeyMatcher {

  private final AppHashKeyLoader appHashKeyLoader;
  private final ResAppDefinitionService resAppDefinitionService;

  public AppHashKeyMatcher(AppHashKeyLoader appHashKeyLoader,
      ResAppDefinitionService resAppDefinitionService) {
    this.appHashKeyLoader = appHashKeyLoader;
    this.resAppDefinitionService = resAppDefinitionService;
  }

  /**
   * 根据日志事件匹配应用
   *
   * @param logEvent 日志事件
   *
   * @return 匹配结果，包含appId和是否为新应用
   */
  public AppMatchResult matchApp(AbstractLogEvent logEvent) {
    try {
      // 1. 根据日志事件生成hashKey
      List<ResAppHashMetaData> hashKeys = generateHashKeys(logEvent);

      if (CollectionUtil.isEmpty(hashKeys)) {
        log.warn("应用匹配-无法生成hashKey，dip:{}, dport:{}, domain:{}",
            logEvent.getDip(), logEvent.getDport(), StrUtil.toLowerCase(logEvent.getReqDomain()));
        return AppMatchResult.notFound();
      }

      // 2. 遍历hashKey进行匹配
      for (ResAppHashMetaData resAppHashMetaData : hashKeys) {
        AppMatchInfo matchInfo = appHashKeyLoader.getAppMatchInfo(resAppHashMetaData.getHashKey());
        if (matchInfo != null) {
          // 3. 检查是否需要进一步匹配拆分应用
          Long finalAppId = matchSplitApp(matchInfo, logEvent);
          return AppMatchResult.found(finalAppId, resAppHashMetaData);
        }
      }

      // 4. 未匹配到现有应用，返回第一个hashKey用于创建新应用
      return AppMatchResult.notFound(hashKeys.getFirst());

    } catch (Exception e) {
      log.error("应用匹配-匹配过程发生异常", e);
      return AppMatchResult.notFound();
    }
  }

  /**
   * 根据日志事件生成hashKey列表
   */
  private List<ResAppHashMetaData> generateHashKeys(AbstractLogEvent logEvent) {
    ResAppDefinitionConfig config = resAppDefinitionService.getResAppDefinitionConfig();
    String appDefinitionMode = config.getAppDefinitionMode();
    Integer appDefinitionSteps = Integer.valueOf(config.getAppDefinitionSteps());

    String dip = logEvent.getDip();
    String dport = String.valueOf(logEvent.getDport());
    // 获取域名并转小写
    String domain = StrUtil.toLowerCase(logEvent.getReqDomain());

    return switch (appDefinitionMode) {
      case "ipPort" -> generateIpPortHashKeys(dip, dport, appDefinitionSteps);
      case "ipPortHost" -> generateIpPortHostHashKeys(dip, dport, domain, appDefinitionSteps);
      case "host" -> generateHostHashKeys(domain, dip, dport, appDefinitionSteps);
      default -> {
        log.warn("应用匹配-未知的应用定义模式: {}", appDefinitionMode);
        yield new ArrayList<>();
      }
    };
  }

  /**
   * 生成ipPort模式的hashKey
   */
  private List<ResAppHashMetaData> generateIpPortHashKeys(String dip, String dport, Integer appDefinitionSteps) {
    if (CharSequenceUtil.isBlank(dip) || CharSequenceUtil.isBlank(dport)) {
      return new ArrayList<>();
    }

    String expandedIp = NetIpUtil.expandIPv6(dip);
    return CollectionUtil.newArrayList(generateHashKey(expandedIp, dport, null, appDefinitionSteps));
  }

  /**
   * 生成ipPortHost模式的hashKey
   */
  private List<ResAppHashMetaData> generateIpPortHostHashKeys(String dip, String dport, String domain, Integer appDefinitionSteps) {
    if (CharSequenceUtil.isBlank(dip) || CharSequenceUtil.isBlank(dport)) {
      return new ArrayList<>();
    }

    String expandedIp = NetIpUtil.expandIPv6(dip);
    String finalDomain = domain;

    // 如果domain为空，使用ip_port作为domain
    if (CharSequenceUtil.isBlank(domain)) {
      finalDomain = expandedIp + "_" + dport;
      log.debug("应用匹配-domain为空，使用ip_port作为domain: {}", finalDomain);
    }

    return CollectionUtil.newArrayList(generateHashKey(expandedIp, dport, finalDomain, appDefinitionSteps));
  }

  /**
   * 生成host模式的hashKey
   */
  private List<ResAppHashMetaData> generateHostHashKeys(String domain, String dip, String dport, Integer appDefinitionSteps) {
    if (CharSequenceUtil.isNotBlank(domain)) {
      return CollectionUtil.newArrayList(generateHashKey(null, null, domain, appDefinitionSteps));
    } else {
      log.debug("应用匹配-host模式但domain为空，降级使用ipPort模式");
      return generateIpPortHashKeys(dip, dport, appDefinitionSteps);
    }
  }

  /**
   * 生成单个hashKey
   */
  private ResAppHashMetaData generateHashKey(String ip, String port, String domain, Integer appDefinitionSteps) {
    List<String> keys = new ArrayList<>();

    if (CharSequenceUtil.isNotBlank(ip)) {
      keys.add(ip);
    }
    if (CharSequenceUtil.isNotBlank(port)) {
      keys.add(port);
    }
    if (CharSequenceUtil.isNotBlank(domain)) {
      keys.add(domain);
    }
    if (appDefinitionSteps != null) {
      keys.add(appDefinitionSteps.toString());
    }

    String keyStr = CollectionUtil.join(keys, "_");
    long hashKey = StringToLongUtil.stringToLong(keyStr);

    log.debug("应用匹配-生成hashKey: {} -> {}", keyStr, hashKey);
    return new ResAppHashMetaData(hashKey,keyStr);
  }

  /**
   * 匹配拆分应用
   */
  private Long matchSplitApp(AppMatchInfo matchInfo, AbstractLogEvent logEvent) {
    // 如果没有拆分应用，直接返回主应用ID
    if (CollectionUtil.isEmpty(matchInfo.getSplitAppList())) {
      return matchInfo.getAppId();
    }

    // 根据URL前缀匹配拆分应用
    String apiPath = ApiPathSegmentUtils.rebuildPathFromSegments(logEvent.getApiPathSegments());
    if (CharSequenceUtil.isNotBlank(apiPath)) {
      for (AppMatchInfo.SplitAppInfo splitApp : matchInfo.getSplitAppList()) {
        if (CharSequenceUtil.isNotBlank(splitApp.getUrlPrefix()) &&
            apiPath.startsWith(splitApp.getUrlPrefix())) {
          log.debug("应用匹配-匹配到拆分应用: {} -> {}", splitApp.getUrlPrefix(), splitApp.getAppId());
          return splitApp.getAppId();
        }
      }
    }

    // 未匹配到拆分应用，返回主应用ID
    return matchInfo.getAppId();
  }

  /**
   * 获取AppHashKeyLoader实例（用于缓存更新）
   */
  public AppHashKeyLoader getAppHashKeyLoader() {
      return appHashKeyLoader;
  }

}