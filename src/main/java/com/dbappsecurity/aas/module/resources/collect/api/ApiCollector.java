package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.ApiCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * API资源收集器
 *
 * @author spike.wang
 * @ClassName ApiCollector.java
 * @createTime 2025/10/27 10:59:00
 */
@Slf4j
@Component
public class ApiCollector {

  private final ApiCollectingConfig apiCollectingConfig;

  private final ResApiService resApiService;

  private final ApiMatchService apiMatchService;

  private final Snowflake snowflake;

  private final ArrayBlockingQueue<ResApi> newResApiQueue;

  private final AtomicBoolean persistRunFlag;

  private final ExecutorService persistThreadExecutorService;

  public ApiCollector(AppConfig appConfig, ResApiService resApiService, ApiMatchService apiMatchService,
      Snowflake snowflake) {
    this.apiCollectingConfig = appConfig.getApiCollecting();
    this.resApiService = resApiService;
    this.apiMatchService = apiMatchService;
    this.snowflake = snowflake;
    this.newResApiQueue = new ArrayBlockingQueue<>(65530);
    this.persistRunFlag = new AtomicBoolean(true);
    this.persistThreadExecutorService = Executors.newThreadPerTaskExecutor(ThreadFactoryBuilder.create().setNamePrefix("new-api-save-").build());
  }

  @EventListener(ApplicationStartedEvent.class)
  public void startPersistThread() {
    this.persistThreadExecutorService.submit(this::persistNewResApiCache);
    log.info("API新资源异步入库线程已启动");
  }

  @EventListener(ContextClosedEvent.class)
  public void stopPersistThread() {
    this.persistRunFlag.set(false);
    log.info("API新资源异步入库线程运行标识已设为false");
    this.persistThreadExecutorService.shutdown();
  }


  public Long collectApi(AuditLogEvent auditLogEvent, String appId) {
    // API资源收集开关是否开启
    if (Boolean.FALSE.equals(this.apiCollectingConfig.getEnable())) {
      return null;
    }
    // 当前日志是否是api
    if (auditLogEvent.getIsApiAudit() != 1) {
      return null;
    }
    // 必要字段appId判断
    if (CharSequenceUtil.isEmpty(appId)) {
      log.info("审计日志{}的应用ID为空，跳过API资源收集", auditLogEvent.getAuditId());
      return null;
    }
    // 必要字段httpMethod判断
    String httpMethod = auditLogEvent.getHttpMethod();
    if (CharSequenceUtil.isEmpty(httpMethod)) {
      log.info("审计日志{}的httpMethod为空，跳过API资源收集", auditLogEvent.getAuditId());
      return null;
    }
    //必要字段reqUrl非空判断
    String reqUrl = auditLogEvent.getReqUrl();
    if (CharSequenceUtil.isEmpty(reqUrl)) {
      log.info("审计日志{}的reqUrl为空，跳过API资源收集", auditLogEvent.getAuditId());
      return null;
    }
    // 当apiPath包含空字符乱码数据时，做特殊处理，防止保存数据库出错
    auditLogEvent.setReqUrl(reqUrl.replace("\u0000", ""));
    Map<String, String> apiPathSegments = auditLogEvent.getApiPathSegments();
    apiPathSegments.forEach((key, value) -> apiPathSegments.put(key, value.replace("\u0000", "")));

    Long apiId = null;
    try {
      apiId = this.getOrBuildResApiId(auditLogEvent, appId);
    } catch (Exception e) {
      log.warn("API资源收集出现异常", e);
      return null;
    } finally {
      auditLogEvent.setApiId(apiId == null ? null : apiId.toString());
    }

    return apiId;
  }


  private Long getOrBuildResApiId(AuditLogEvent auditLogEvent, String appId) {
    //后续优化，这里重建字符串会产生大量对象
    String reqUrlNoQueryString = ApiPathSegmentUtils.rebuildPathFromSegments(auditLogEvent.getApiPathSegments());
    Long apiId = this.apiMatchService.getApiId(appId, auditLogEvent.getHttpMethod(), auditLogEvent.getApiPathSegments(),
        reqUrlNoQueryString);
    if (apiId != null) {
      return apiId;
    }

    // 没有匹配到已知的API，生成新的
    ResApi resApi = this.buildResApiByLog(auditLogEvent, appId, reqUrlNoQueryString);
    //尝试把API信息放入匹配缓存，多个线程同时把一个Hash放入缓存时，只有第一个生效，这里判断是不是当前线程生效了，如果是，则把当前API入库
    boolean isCurrentApi = this.apiMatchService.addResApi(resApi);
    if (isCurrentApi) {
      try {
        boolean offerSuccess = this.newResApiQueue.offer(resApi, 1L, TimeUnit.MINUTES);
        if (!offerSuccess) {
          //入库超时，下次遇到了会重新入库，本次API ID是错的，把Hash从缓存中移除。
          //在这1分钟内如果有同一个路径进来，也会匹配到错误的ID，但已无法追溯
          //这里没法重试入库，因为一旦放入缓冲队列超时，则说明当前入库压力很大，
          // 内存中不能无限缓存，只能先保审计日志入库主流程，API ID错误就先错误，比一直缓存导致kafka日志自动清理导致数据丢失强
          this.apiMatchService.removeApiHashCache(resApi.getApiHash());
          log.warn(
              "审计日志{}生成API资源时，放入队列失败，缓存中放了Key但未入库，可能入库线程繁忙，此条API丢弃，API ID {} 已不准确。"
                  + "appId={}, httpMethod={}, reqUrl={}",
              resApi.getApiId(), auditLogEvent.getAuditId(), appId, auditLogEvent.getHttpMethod(), auditLogEvent.getReqUrl());
        }
      } catch (Exception e) {
        log.warn(
            "审计日志{}生成API资源时，放入队列被中断，此条API {} 丢弃。appId={}, httpMethod={}, reqUrl={}",
            resApi.getApiId(), auditLogEvent.getAuditId(), appId, auditLogEvent.getHttpMethod(), auditLogEvent.getReqUrl(), e);
        Thread.currentThread().interrupt();
      }
      apiId = Long.valueOf(resApi.getApiId());
    } else {
      //当前线程生成的API资源并没有被缓存接受，说明其他线程抢先生成了这条API，再次匹配取最新的值
      apiId = this.apiMatchService.getApiId(appId, auditLogEvent.getHttpMethod(), auditLogEvent.getApiPathSegments(),
          reqUrlNoQueryString);
    }

    return apiId;
  }


  /**
   * 根据日志信息构建API资源信息
   *
   * @param auditLogEvent       日志信息
   * @param appId               应用ID
   * @param reqUrlNoQueryString 不带查询参数的请求路径，用于构建API对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApi 构建出来的API资源信息
   *
   * @author spike.wang
   * @date 2023/5/16 19:56
   */
  private ResApi buildResApiByLog(AuditLogEvent auditLogEvent, String appId, String reqUrlNoQueryString) {
    ResApi resApi = new ResApi();
    resApi.setApiId(this.snowflake.nextIdStr())
        .setAppId(appId)
        .setApiPath(reqUrlNoQueryString)
        .setApiMethod(auditLogEvent.getHttpMethod())
        .setApiLifeCycle(ResLifeCycleEnum.NEW)
        .setApiVisitNum(0L)
        .setApiNoRepeatDataVolume(0L)
        .setApiPathSegments(auditLogEvent.getApiPathSegments())
        .setDiscoverTime(auditLogEvent.getLogLocalTime())
        .setLastActiveTime(auditLogEvent.getLogLocalTime());

    Integer isApiAudit = auditLogEvent.getIsApiAudit();
    resApi.setApiClass(this.parseApiClass(isApiAudit));

    try {
      String contentType = auditLogEvent.getContentType();
      Set<String> mimeTypeSubtypes = this.parseSubContentTypes(contentType);
      resApi.setApiContentType(
          mimeTypeSubtypes.stream().filter(CharSequenceUtil::isNotBlank).collect(Collectors.joining(StringPool.COMMA)));
    } catch (Exception e) {
      log.warn("API资源收集无法解析content-type", e);
      resApi.setApiContentType("");
    }

    resApi.setApiDestDomain("");
    resApi.setApiSrcDomain("");
    // 判断API资源是否为扫描类资产，如果 rsp_success = 0 且 初次入库，则是扫描类资产
    if (auditLogEvent.getRspSuccess() == 0) {
      resApi.setIsScanningAssets(1);
    }
    resApi.updateApiMaskAndHash();

    return resApi;
  }


  /**
   * 解析API的类型，是API还是URL
   *
   * @param isApiAudit 审计日志中的"是否是API“的判断结果信息
   *
   * @return com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum API类型枚举
   *
   * @author spike.wang
   * @date 2023/5/16 19:57
   */
  public ApiClassEnum parseApiClass(Integer isApiAudit) {
    isApiAudit = ObjectUtil.defaultIfNull(isApiAudit, 1);

    return ApiClassEnum.convert(isApiAudit);
  }

  /**
   * @return java.util.Set<java.lang.String>
   *
   * @author stream.shen
   * @date 2023/10/11 14:11
   */
  public Set<String> parseSubContentTypes(String contentTypeValue) {
    return CharSequenceUtil.split(contentTypeValue, StringPool.COMMA, 0, true, true)
        .stream().map(this::parseSubContentType).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());
  }


  /**
   * 解析content-type
   *
   * <br>
   * 兼容以下原始数据的content-type提取：
   * <ul>
   *   <li>application/x-gzip, text/plain;</li>
   *   <li>text/html,text/html; Charset=gb2312</li>
   *   <li>text/plain, </li>
   *   <li>application/octet-streamDateThu, 07 Sep 2023 02:17:31 GMT"9deda9"Keep-Alivetimeout=4</li>
   * </ul>
   * 分别提取为：
   * <ul>
   *   <li>application/x-gzip,text/plain</li>
   *   <li>text/html</li>
   *   <li>text/plain</li>
   *   <li>application/octet-stream</li>
   * </ul>
   *
   * @param contentTypeValue content-type的原始数据，数据格式及其复杂
   *
   * @return java.lang.String 解析出的content-type例如application/json
   *
   * @author stream.shen
   * @date 2023/5/16 19:56
   */
  public String parseSubContentType(String contentTypeValue) {
    if (CharSequenceUtil.isBlank(contentTypeValue)) {
      return null;
    }
    if (!CharSequenceUtil.contains(contentTypeValue, "/")) {
      return null;
    }

    String str = CharSequenceUtil.replace(contentTypeValue, "[A-Z]{1}", parameter -> " ");
    str = CharSequenceUtil.trim(str);
    str = CharSequenceUtil.subBefore(str, " ", false);
    str = CharSequenceUtil.subBefore(str, ";", false);
    return str;
  }

  /**
   * 定时将新API缓存数据持久化到数据库。正常运行期间一直入库，
   *
   * @author spike.wang
   * @date 2025/11/6 14:23
  */
  public void persistNewResApiCache() {
    //批量大小，暂时和Mybatis Plus的批量保持一致
    int batchSize = Constants.DEFAULT_BATCH_SIZE;
    //最大等待时间，暂时写死
    int maxWaitSeconds = 10;
    while (this.persistRunFlag.get()) {
      try {
        long start = System.currentTimeMillis();
        ArrayList<ResApi> newApiList = new ArrayList<>(batchSize);
        while (newApiList.size() < batchSize && System.currentTimeMillis() - start < maxWaitSeconds * 1000L) {
          ResApi resApi = this.newResApiQueue.poll(maxWaitSeconds, TimeUnit.SECONDS);
          if (resApi == null) {
            break;
          }
          newApiList.add(resApi);
        }
        if (CollUtil.isNotEmpty(newApiList)) {
          long saveStart = System.currentTimeMillis();
          this.resApiService.saveBatch(newApiList);
          log.info("新生成的API资源入库{}条，入库耗时{}ms", newApiList.size(), System.currentTimeMillis() - saveStart);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("API新资源异步入库线程被中断", e);
      } catch (Exception e) {
        log.warn("API新资源异步入库异常，已忽略以免影响下次执行", e);
      }
    }
  }

}
