package com.dbappsecurity.aas.module.resources.collect.url;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UrlCollectingConfig;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.LogTypeEnum;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * URL资源收集器
 *
 * @author spike.wang
 * @ClassName UrlCollector.java
 * @createTime 2024/2/18 17:02:00
 */
@Slf4j
@Component
public class UrlCollector {

  /**
   * 提取MIME类型的正则。先拿URL入库做实验，后续如果效果可以则抽出工具类。 MIME类型字符标准：rfc2045的5.1章节
   */
  private static final Pattern MIME_TYPE_PATTERN = Pattern.compile("(?:^|,)\\s*(\\w+/[-+.\\w]+)");

  private final ResUrlService resUrlService;

  private final UrlMatchService urlMatchService;

  private final UrlCollectingConfig urlCollectingConfig;

  private final DictIpService dictIpService;

  private final ResUrlIncrementCache resUrlIncrementCache;

  public UrlCollector(ResUrlService resUrlService, UrlMatchService urlMatchService, AppConfig appConfig,
      DictIpService dictIpService, ResUrlIncrementCache resUrlIncrementCache) {
    this.resUrlService = resUrlService;
    this.urlMatchService = urlMatchService;
    this.urlCollectingConfig = appConfig.getUrlCollecting();
    this.dictIpService = dictIpService;
    this.resUrlIncrementCache = resUrlIncrementCache;
  }

  /**
   * 收集URL资源
   *
   * @param auditLogEvent 审计日志
   * @param appId         应用ID
   *
   * @return java.lang.Long URL ID
   *
   * @author spike.wang
   * @date 2024/3/13 10:22
   */
  public Long collectUrl(AuditLogEvent auditLogEvent, String appId) {
    if (Boolean.FALSE.equals(this.urlCollectingConfig.getEnable())) {
      return null;
    }

    if (auditLogEvent.getIsApiAudit() != 0) {
      return null;
    }

    if (CharSequenceUtil.isEmpty(appId)) {
      log.debug("审计日志{}的应用ID为空，跳过URL资源收集", auditLogEvent.getAuditId());
      return null;
    }

    String httpMethod = auditLogEvent.getHttpMethod();
    if (CharSequenceUtil.isEmpty(httpMethod)) {
      log.debug("审计日志{}的httpMethod为空，跳过URL资源收集", auditLogEvent.getHttpMethod());
      return null;
    }

    String reqUrl = auditLogEvent.getReqUrl();
    if (CharSequenceUtil.isEmpty(reqUrl)) {
      log.debug("审计日志{}的reqUrl为空，跳过URL资源收集", auditLogEvent.getAuditId());
      return null;
    }
    // 当apiPath包含空字符乱码数据时，做特殊处理，防止保存数据库出错
    auditLogEvent.setReqUrl(reqUrl.replace("\u0000", ""));
    Map<String, String> apiPathSegments = auditLogEvent.getApiPathSegments();
    apiPathSegments.forEach((key, value) -> apiPathSegments.put(key, value.replace("\u0000", "")));

    //匹配URL，获取增量数据
    ResUrlIncrement resUrlIncrement;
    try {
      resUrlIncrement = this.getResUrlIncrement(auditLogEvent, appId);
    } catch (Exception e) {
      log.warn("审计日志{}的URL资源收集出现异常", auditLogEvent.getAuditId(), e);
      return null;
    }

    //根据审计日志更新URL缓存
    try {
      this.updateResUrlByLog(resUrlIncrement, auditLogEvent);
      resUrlIncrement.setDebugAppId(appId);
      resUrlIncrement.setDebugReqUrl(auditLogEvent.getReqUrl());
      resUrlIncrement.setDebugHttpMethod(auditLogEvent.getHttpMethod());
    } catch (Exception e) {
      log.warn("内存中更新URL资源增量缓存{}时出错", resUrlIncrement.getUrlId(), e);
    } finally {
      resUrlIncrement.release();
    }

    return resUrlIncrement.getUrlId();
  }

  /**
   * 匹配并获取URL增量缓存。如果不存在则立即入库
   *
   * @param auditLogEvent 审计日志
   * @param appId         应用ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement URL增量缓存
   *
   * @author spike.wang
   * @date 2024/3/13 10:29
   */
  private ResUrlIncrement getResUrlIncrement(AuditLogEvent auditLogEvent, String appId) {
    //reqPath基于API段信息重建URL，用于规范化URL路径。req_url字段带有查询参数，不能直接拿来做匹配。不能直接拿问号去参数，因为后台去参数有了其他逻辑了
    String reqPathWithoutQueryString = ApiPathSegmentUtils.rebuildPathFromSegments(auditLogEvent.getApiPathSegments());
    String httpMethod = auditLogEvent.getHttpMethod();

    //线程安全操作：根据reqPath、HTTP方法、应用ID匹配URL，如果内存和库中都找不到，则立即入库URL。如果有异常则直接抛到上层
    Long urlId;
    try {
      urlId = this.urlMatchService.matchOrAddUrl(reqPathWithoutQueryString, httpMethod, appId, () -> {
        ResUrl resUrl = this.buildResUrl(auditLogEvent, appId, reqPathWithoutQueryString);

        return Long.parseLong(resUrl.getUrlId());
      });
    } catch (DuplicateKeyException e) {
      //可能出现在应用合并的场景下，正在合并的过程中，新合并出来的应用的URL一边入库，URL资源收集一边在发现新URL
      log.info("URL收集逻辑入库新数据出现重复，可能正在并发修改，主动重新加载URL缓存尝试自愈。异常描述：{}",
          e.getCause().getMessage());
      //此条应用的此条URL从匹配缓存中删除，重新从数据库拉取匹配
      this.urlMatchService.invalidateCache(reqPathWithoutQueryString, httpMethod, appId);
      urlId = this.urlMatchService.matchUrl(reqPathWithoutQueryString, httpMethod, appId);
      if (urlId == null) {
        //再次匹配结果依然为空，可能应用在此期间又被合并走了，这种情况需要重新走应用匹配，几率很小，问题多了再处理
        throw e;
      }
    }

    return this.resUrlIncrementCache.get(urlId);
  }

  /**
   * 根据审计日志信息构建URL
   *
   * @param auditLogEvent             审计日志
   * @param appId                     应用ID
   * @param reqPathWithoutQueryString 请求路径（去参数）
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResUrl 生成并入库的URL资源
   *
   * @author spike.wang
   * @date 2024/3/13 10:55
   */
  private ResUrl buildResUrl(AuditLogEvent auditLogEvent, String appId, String reqPathWithoutQueryString) {
    ResUrl resUrl = new ResUrl()
        .setUrlPath(reqPathWithoutQueryString)
        .setUrlVisitNum(0L)
        .setApiPathSegments(auditLogEvent.getApiPathSegments())
        .setAppId(appId)
        .setDiscoverTime(auditLogEvent.getLogLocalTime())
        .setLastActiveTime(auditLogEvent.getLogLocalTime())
        .setHttpMethod(auditLogEvent.getHttpMethod())
        .setUrlVisitNum(0L)
        .setApiNoRepeatDataVolume(0L)
        .setUrlContentType(CollUtil.join(this.parseContentType(auditLogEvent.getContentType()), ","))
        .setUrlDestDomain(this.dictIpService.getDomainByDictIp(auditLogEvent.getDip()))
        .setUrlSrcDomain(this.dictIpService.getDomainByDictIp(auditLogEvent.getSip()))
        .setSip(auditLogEvent.getSip())
        .setRspCode(auditLogEvent.getRspCode());

    this.resUrlService.save(resUrl);

    return resUrl;
  }

  /**
   * 根据审计日志信息更新URL缓存
   *
   * @param resUrlIncrement URL增量缓存
   * @param auditLogEvent   审计日志
   *
   * @author spike.wang
   * @date 2024/3/13 10:56
   */
  private void updateResUrlByLog(ResUrlIncrement resUrlIncrement, AuditLogEvent auditLogEvent) {
    resUrlIncrement.addReqDataTagNames(auditLogEvent.getReqDataTagNameAll());

    resUrlIncrement.addRspDataTagNames(auditLogEvent.getRspDataTagNameAll());

    resUrlIncrement.refreshActiveTime(auditLogEvent.getEventTime());

    if (auditLogEvent.getLogType() == LogTypeEnum.AUDIT) {
      resUrlIncrement.increaseUrlVisitNum();
    }

    Set<String> contentTypeSet = this.parseContentType(auditLogEvent.getContentType());
    resUrlIncrement.addContentTypes(contentTypeSet);

    resUrlIncrement.addUrlTypes(auditLogEvent.getApiType());

    List<String> destDomainList = this.dictIpService.getDomainListByDictIp(auditLogEvent.getDip());
    resUrlIncrement.addDestDomain(destDomainList);

    List<String> srcDomainList = this.dictIpService.getDomainListByDictIp(auditLogEvent.getSip());
    resUrlIncrement.addSrcDomain(srcDomainList);

    resUrlIncrement.addSip(auditLogEvent.getSip());

    resUrlIncrement.addRspCode(auditLogEvent.getRspCode());
  }

  /**
   * 解析content-type。使用正则的方案，先拿URL做实验，如果可以再移入API做统一逻辑
   *
   * @param contentTypeValue 日志中的content-type原始信息
   *
   * @return java.util.Set<java.lang.String> 解析出来的content-type去重列表
   *
   * @author spike.wang
   * @date 2024/3/13 10:57
   */
  private Set<String> parseContentType(String contentTypeValue) {
    // rfc2045：分号前面是类型，分号后面是参数。https://www.rfc-editor.org/rfc/rfc2045#section-5.1
    String mimeTypes = CharSequenceUtil.subBefore(contentTypeValue, ';', false);
    if (CharSequenceUtil.isEmpty(mimeTypes)) {
      return Collections.emptySet();
    }

    Set<String> resultSet = HashSet.newHashSet(1);
    Matcher mimeMatcher = MIME_TYPE_PATTERN.matcher(mimeTypes);
    while (mimeMatcher.find()) {
      String mimeType = mimeMatcher.group(1);
      if (CharSequenceUtil.isNotEmpty(mimeType)) {
        resultSet.add(mimeType);
      }
    }

    return resultSet;
  }

}
