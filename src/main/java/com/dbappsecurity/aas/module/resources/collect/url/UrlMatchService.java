package com.dbappsecurity.aas.module.resources.collect.url;

import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UrlCollectingConfig;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppMergeUrlEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeUrlStartEvent;
import com.dbappsecurity.aas.event.ResUrlDeleteEvent;
import com.dbappsecurity.aas.event.ResUrlMergeEvent;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.resources.collect.common.CacheRandomExpiry;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * URL匹配服务
 *
 * @author spike.wang
 * @ClassName UrlMatchService.java
 * @createTime 2024/2/18 17:10:00
 */
@Slf4j
@Service
public class UrlMatchService {

  /**
   * 缓存过期时间
   */
  public static final Duration CACHE_EXPIRE_DURATION = Duration.ofDays(1L);

  private final ResUrlService resUrlService;

  private final UrlCollectingConfig urlCollectingConfig;

  /**
   * URL信息与ID对应关系缓存
   */
  private final LoadingCache<UrlCacheKey, Long> urlIdCaching;

  /**
   * 应用ID与锁的对应关系，当应用合并时上锁，阻止新URL创建
   */
  private final Cache<String, ReentrantReadWriteLock> appLockCache;

  public UrlMatchService(ResUrlService resUrlService, AppConfig appConfig) {
    this.resUrlService = resUrlService;
    this.urlCollectingConfig = appConfig.getUrlCollecting();
    this.urlIdCaching = Caffeine.newBuilder()
        .maximumSize(this.urlCollectingConfig.getMaxCacheCount())
        .expireAfter(new CacheRandomExpiry<>()
            //每项缓存1天之内随机过期
            .setExpireAfterCreateMaxTime(CACHE_EXPIRE_DURATION))
        .build(this::getUrlIdFromDb);
    this.appLockCache = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofDays(2L))
        .build();
  }

  /**
   * 启动时初始化，从数据库中拉取最近活跃过的URL信息
   *
   * @author spike.wang
   * @date 2024/3/13 11:38
   */
  @EventListener(ApplicationStartedEvent.class)
  public void init() {
    Integer maxCacheCount = this.urlCollectingConfig.getMaxCacheCount();
    long startMs = System.currentTimeMillis();
    this.resUrlService.listUrlStreamingByCount(maxCacheCount, this::addResUrl);
    long endMs = System.currentTimeMillis();
    log.info("URL匹配缓存加载了最近的{}条数据，耗时{}秒", this.urlIdCaching.estimatedSize(), (endMs - startMs) / 1000);
  }

  /**
   * 往缓存中添加URL信息
   *
   * @param resUrl 被添加的URL信息
   *
   * @author spike.wang
   * @date 2024/3/19 14:24
   */
  public void addResUrl(ResUrl resUrl) {
    UrlCacheKey urlCacheKey = new UrlCacheKey(resUrl.getUrlPath(), resUrl.getHttpMethod(), resUrl.getAppId());
    Long urlIdLong = Long.valueOf(resUrl.getUrlId());

    this.urlIdCaching.put(urlCacheKey, urlIdLong);
  }


  /**
   * 从数据库中获取URL信息
   *
   * @param urlCacheKey URL缓存key，复合字段
   *
   * @return java.lang.Long URL ID
   *
   * @author spike.wang
   * @date 2024/3/13 11:39
   */
  private Long getUrlIdFromDb(UrlCacheKey urlCacheKey) {
    return this.resUrlService.getIdByUrl(urlCacheKey.url(), urlCacheKey.httpMethod(), urlCacheKey.appId());
  }

  /**
   * 根据URL、HTTP方法、应用ID匹配URL。注意URL必须是去参数的URL，不能直接拿审计日志的req_url。可使用ApiPathSegmentUtils来重组路径
   *
   * @param url        去参数后的URL路径，可使用ApiPathSegmentUtils来重组路径
   * @param httpMethod HTTP方法
   * @param appId      应用ID
   *
   * @return java.lang.Long 匹配到的URL ID
   *
   * @author spike.wang
   * @date 2024/3/13 11:41
   */
  public Long matchUrl(String url, String httpMethod, String appId) {
    return this.urlIdCaching.get(new UrlCacheKey(url, httpMethod, appId));
  }


  /**
   * 使URL匹配缓存失效（后续再次匹配会从数据库加载）
   *
   * @param url        去参数后的URL路径，可使用ApiPathSegmentUtils来重组路径
   * @param httpMethod HTTP方法
   * @param appId      应用ID
   *
   * @author spike.wang
   * @date 2024/4/18 20:34
   */
  public void invalidateCache(String url, String httpMethod, String appId) {
    this.urlIdCaching.invalidate(new UrlCacheKey(url, httpMethod, appId));
  }

  /**
   * 匹配URL，如果不存在则新增。此方法线程安全，多个线程不会同时新增同一条URL
   *
   * @param url           去参数后的URL路径
   * @param httpMethod    HTTP方法
   * @param appId         应用ID
   * @param urlIdSupplier URL新增方法，返回URL ID
   *
   * @return java.lang.Long 匹配到的URL ID
   *
   * @author spike.wang
   * @date 2024/3/13 11:42
   */
  public Long matchOrAddUrl(String url, String httpMethod, String appId, LongSupplier urlIdSupplier) {
    return this.urlIdCaching.get(new UrlCacheKey(url, httpMethod, appId), k -> {
      //内存中没有，就尝试从数据库中拉取
      Long urlId = this.getUrlIdFromDb(k);
      if (urlId == null) {
        //数据库中也没找到，开始尝试创建新的URL资源并入库。此时有两种可能，
        //1. 数据库中真的没有此条URL（绝大多数情况）；
        //2. 这个应用正在合并中，当前是新应用且URL正在合并中，还没有合并过来（应用合并没有事务）
        //如果是第二种可能，那么这里就不能立即创建URL，而是等合并完成后，再找找有没有URL，如果确定没有，再创建。
        //使用读写锁，锁的粒度为应用
        ReentrantReadWriteLock appLock = this.appLockCache.get(appId, id -> new ReentrantReadWriteLock());
        //走读写锁中的读锁，多个线程可以同时上读锁，多个线程可以同时给一个应用新增URL
        //Caffeine的缓存get方法确保了同一个应用的同一个URL只有一个线程会走到这里
        //如果此条应用正在走应用合并，那么此条应用就被上了写锁，这里的读锁将会阻塞，直到合并完成释放写锁
        appLock.readLock().lock();
        try {
          //应用锁定成功，有可能是刚从应用合并的写锁中释放出来，可能URL已经被合过来了，此时从数据库中再次查找URL
          urlId = this.getUrlIdFromDb(k);
          if (urlId == null) {
            //URL依然不存在，则立即入库，生成URL ID
            urlId = urlIdSupplier.getAsLong();
          }
        } finally {
          appLock.readLock().unlock();
        }
      }

      return urlId;
    });
  }

  /**
   * URL合并时回调，清理掉这个URL涉及到的缓存
   *
   * @param resUrlMergeEvent URL合并事件
   *
   * @author spike.wang
   * @date 2024/3/12 0:02
   */
  @EventListener(ResUrlMergeEvent.class)
  public void onResUrlMerge(ResUrlMergeEvent resUrlMergeEvent) {
    Collection<String> fromUrlIds = resUrlMergeEvent.getFromUrlIds();
    Set<Long> invalidUrlIdSet = fromUrlIds.stream().map(Long::parseLong).collect(Collectors.toSet());
    invalidUrlIdSet.add(Long.valueOf(resUrlMergeEvent.getToUrlId()));
    //URL被合并走了，从缓存中删除这些URL ID。这里不维护反向的Map，节省内存。URL合并是低频事件。
    List<Long> invalidedUrlIdList = new ArrayList<>(invalidUrlIdSet.size());
    this.urlIdCaching.asMap().entrySet().removeIf(entry -> {
      if (invalidUrlIdSet.contains(entry.getValue())) {
        invalidedUrlIdList.add(entry.getValue());
        return true;
      }

      return false;
    });
    log.debug("URL匹配服务已完成URL合并事件的处理，已清理URL缓存：{}", invalidedUrlIdList);
  }

  /**
   * 应用合并事件处理，合并之后从缓存中删除被合并的缓存
   *
   * @param resAppMergeEvent 应用合并事件
   *
   * @author spike.wang
   * @date 2024/3/22 15:46
   */
  @EventListener(ResAppMergeEvent.class)
  public void onResAppMerge(ResAppMergeEvent resAppMergeEvent) {
    Collection<String> fromAppIds = resAppMergeEvent.getFromAppIds();
    Set<String> invalidAppIdSet = new HashSet<>(fromAppIds);
    invalidAppIdSet.add(resAppMergeEvent.getToAppId());
    //应用被合并走了，从缓存中删除这些应用ID。这里不维护反向的Map，节省内存。应用合并是低频事件。
    List<Long> invalidedUrlIdList = new ArrayList<>(invalidAppIdSet.size());
    this.urlIdCaching.asMap().entrySet().removeIf(entry -> {
      if (invalidAppIdSet.contains(entry.getKey().appId())) {
        invalidedUrlIdList.add(entry.getValue());
        return true;
      }

      return false;
    });
    log.info("URL匹配服务已完成应用合并事件的处理，已完成URL缓存的清理：{}", invalidedUrlIdList);
  }

  /**
   * URL资源删除事件处理，用于流量过滤的场景下删除URL之后清理匹配缓存
   *
   * @param resUrlDeleteEvent URL资源删除事件
   *
   * @author spike.wang
   * @date 2024/4/15 14:19
   */
  @EventListener(ResUrlDeleteEvent.class)
  public void onResUrlDelete(ResUrlDeleteEvent resUrlDeleteEvent) {
    Collection<String> deleteUrlIds = resUrlDeleteEvent.getDeleteUrlIds();
    Set<Long> invalidUrlIdSet = deleteUrlIds.stream()
        .map(Long::valueOf)
        .collect(Collectors.toSet());
    //URL被删除，内存中与此URL关联的匹配缓存删除
    AtomicInteger deleteCount = new AtomicInteger();
    this.urlIdCaching.asMap().entrySet().removeIf(entry -> {
      if (invalidUrlIdSet.contains(entry.getValue())) {
        deleteCount.incrementAndGet();
        return true;
      }

      return false;
    });
    //流量过滤相关的URL资源删除一般会比较多，这里不输出全量列表
    log.info("URL匹配服务已完成URL资源删除事件的处理，已完成URL缓存的清理{}条", deleteCount.get());
  }

  /**
   * 应用合并过程中URL合并开始，把这些应用都暂停新增URL
   *
   * @param resAppMergeUrlStartEvent 应用合并过程中的URL合并开始事件
   *
   * @author spike.wang
   * @date 2024/4/25 14:17
   */
  @EventListener(ResAppMergeUrlStartEvent.class)
  public void onResAppMergeUrlStart(ResAppMergeUrlStartEvent resAppMergeUrlStartEvent) {
    Collection<String> allAppIdList = resAppMergeUrlStartEvent.getAllAppIdList();
    for (String appId : allAppIdList) {
      this.appLockCache.get(appId, k -> new ReentrantReadWriteLock()).writeLock().lock();
    }
  }

  /**
   * 应用合并过程中URL合并结束，把这些应用都继续允许新增URL
   *
   * @param resAppMergeUrlEndEvent 应用合并过程中的URL合并结束事件
   *
   * @author spike.wang
   * @date 2024/4/25 14:17
   */
  @EventListener(ResAppMergeUrlEndEvent.class)
  public void onResAppMergeUrlEnd(ResAppMergeUrlEndEvent resAppMergeUrlEndEvent) {
    Collection<String> allAppIdList = resAppMergeUrlEndEvent.getAllAppIdList();
    for (String appId : allAppIdList) {
      //使用getIfPresent是因为万一真的有意外，出现了没有在onResAppMergeUrlStart出现过的应用，也不会对着一个从未锁定的锁做解锁操作
      ReentrantReadWriteLock readWriteLock = this.appLockCache.getIfPresent(appId);
      if (readWriteLock != null) {
        readWriteLock.writeLock().unlock();
      }
    }
  }

  /**
   * URL转API事件处理，把这些URL的匹配缓存清掉，适配URL转API之后用户手动删除人工划分之后又审计为URL的场景
   *
   * @param resUrlToApiEvent URL转API事件
   *
   * @author spike.wang
   * @date 2024/4/25 21:44
   */
  @EventListener(ResUrlToApiEvent.class)
  public void onResUrlToApi(ResUrlToApiEvent resUrlToApiEvent) {
    Map<String, String> urlApiIdMapping = resUrlToApiEvent.getUrlApiIdMapping();
    Set<Long> urlIdSet = urlApiIdMapping.keySet()
        .stream()
        .map(Long::valueOf)
        .collect(Collectors.toSet());
    //URL被转成了API，从内存中删除这些URL匹配缓存
    List<Long> invalidedUrlIdList = new ArrayList<>(urlApiIdMapping.size());
    this.urlIdCaching.asMap().entrySet().removeIf(entry -> {
      if (urlIdSet.contains(entry.getValue())) {
        invalidedUrlIdList.add(entry.getValue());
        return true;
      }

      return false;
    });
    log.info("URL匹配服务已完成URL转API事件的处理，已完成URL匹配缓存的清理：{}", invalidedUrlIdList);
  }
}
