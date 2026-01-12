package com.dbappsecurity.aas.module.resources.collect.account;

import com.dbappsecurity.aas.config.AccountCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ResAccountMergeEvent;
import com.dbappsecurity.aas.event.ResAppDeleteEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountStartEvent;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.resources.collect.common.CacheRandomExpiry;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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
 * 账号匹配服务，根据账号信息匹配ID
 *
 * @author spike.wang
 * @ClassName AccountMatchService.java
 * @createTime 2024/3/21 10:17:00
 */
@Slf4j
@Service
public class AccountMatchService {

  /**
   * 缓存过期时间
   */
  public static final Duration CACHE_EXPIRE_DURATION = Duration.ofDays(1L);

  private final ResAccountService resAccountService;

  private final AccountCollectingConfig accountCollectingConfig;

  /**
   * 账号信息与ID的缓存关系，key为IP端口，value为应用ID
   */
  private final LoadingCache<AccountCacheKey, Long> accountIdCaching;

  /**
   * 应用ID与锁的对应关系，当应用合并时上锁，阻止新账号创建
   */
  private final Cache<Long, ReentrantReadWriteLock> appLockCache;

  public AccountMatchService(ResAccountService resAccountService, AppConfig appConfig) {
    this.resAccountService = resAccountService;
    this.accountCollectingConfig = appConfig.getAccountCollecting();
    this.accountIdCaching = Caffeine.newBuilder()
        .maximumSize(this.accountCollectingConfig.getMaxCacheCount())
        .expireAfter(new CacheRandomExpiry<>()
            //每项缓存1天之内随机过期
            .setExpireAfterCreateMaxTime(CACHE_EXPIRE_DURATION))
        .build(this::getAccountIdFromDb);
    this.appLockCache = Caffeine.newBuilder()
        .expireAfterAccess(Duration.ofDays(2L))
        .build();
  }


  /**
   * 根据账号信息获取账号ID
   *
   * @param accountCacheKey 账号缓存key
   *
   * @return java.lang.Long 账号ID
   *
   * @author spike.wang
   * @date 2024/3/15 9:54
   */
  private Long getAccountIdFromDb(AccountCacheKey accountCacheKey) {
    ResAccount resAccount = this.resAccountService.getByAccountValueAndAppId(accountCacheKey.account(),
        accountCacheKey.appId());

    return resAccount == null ? null : Long.valueOf(resAccount.getAccountId());
  }


  /**
   * 启动时从数据库拉取最近更新过的应用资源
   *
   * @author spike.wang
   * @date 2024/3/19 17:01
   */
  @EventListener(ApplicationStartedEvent.class)
  private void init() {
    Integer maxCacheCount = this.accountCollectingConfig.getMaxCacheCount();
    long startMs = System.currentTimeMillis();
    this.resAccountService.listAccountIdAppIdStreamingByCount(maxCacheCount, this::addResAccountInfo);
    long endMs = System.currentTimeMillis();
    log.info("账号匹配缓存加载了最近的{}条数据，耗时{}秒", this.accountIdCaching.estimatedSize(),
        (endMs - startMs) / 1000);
  }

  /**
   * 往内存中缓存账号资源信息
   *
   * @param resAccount 账号资源
   *
   * @author spike.wang
   * @date 2024/3/19 0:16
   */
  public void addResAccountInfo(ResAccount resAccount) {
    String appId = resAccount.getAppId();
    long appIdLong = Long.parseLong(appId);

    String accountValue = resAccount.getAccountValue();

    AccountCacheKey appCacheKey = new AccountCacheKey(appIdLong, accountValue);

    String accountId = resAccount.getAccountId();
    long accountIdLong = Long.parseLong(accountId);

    this.accountIdCaching.put(appCacheKey, accountIdLong);
  }


  /**
   * 匹配已有的账号资源，获取资源ID
   *
   * @param appId        应用ID
   * @param accountValue 账号内容
   *
   * @return java.lang.Long 对应的账号资源ID，如果为空说明账号不存在
   *
   * @author spike.wang
   * @date 2024/3/19 0:26
   */
  public Long matchAccount(long appId, String accountValue) {
    return this.accountIdCaching.get(new AccountCacheKey(appId, accountValue), this::getAccountIdFromDb);
  }

  /**
   * 使某条账号资源匹配缓存失效（缓存失效后下次查询会重新从数据库读取）
   *
   * @param appId        应用ID
   * @param accountValue 账号值
   *
   * @author spike.wang
   * @date 2024/4/18 14:15
   */
  public void invalidateCache(long appId, String accountValue) {
    this.accountIdCaching.invalidate(new AccountCacheKey(appId, accountValue));
  }

  /**
   * 匹配已有的账号资源，或新增账号资源
   *
   * @param appId             应用ID
   * @param accountValue      账号内容
   * @param accountIdSupplier 账号资源不存在时，新增账号的方法，新增并返回账号ID
   *
   * @return java.lang.Long 匹配到的或者新增的账号ID
   *
   * @author spike.wang
   * @date 2024/3/19 0:17
   */
  public Long matchOrAddAccount(long appId, String accountValue, LongSupplier accountIdSupplier) {
    return this.accountIdCaching.get(new AccountCacheKey(appId, accountValue), k -> {
      //内存中没有，就尝试从数据库中拉取
      Long accountId = this.getAccountIdFromDb(k);
      if (accountId == null) {
        //数据库中也没找到，开始尝试创建新的账号资源并入库。此时有两种可能，
        //1. 数据库中真的没有此条账号（绝大多数情况）；
        //2. 这个应用正在合并中，当前是新应用且账号正在合并中，还没有合并过来（应用合并没有事务）
        //如果是第二种可能，那么这里就不能立即创建账号，而是等合并完成后，再找找有没有账号，如果确定没有，再创建。
        //使用读写锁，锁的粒度为应用
        ReentrantReadWriteLock appLock = this.appLockCache.get(appId, id -> new ReentrantReadWriteLock());
        //走读写锁中的读锁，多个线程可以同时上读锁，多个线程可以同时给一个应用新增账号
        //Caffeine的缓存get方法确保了同一个应用的同一个账号只有一个线程会走到这里
        //如果此条应用正在走应用合并，那么此条应用就被上了写锁，这里的读锁将会阻塞，直到合并完成释放写锁
        appLock.readLock().lock();
        try {
          //应用锁定成功，有可能是刚从应用合并的写锁中释放出来，可能账号已经被合过来了，此时从数据库中再次查找账号
          accountId = this.getAccountIdFromDb(k);
          if (accountId == null) {
            //账号依然不存在，则立即入库，生成账号ID
            accountId = accountIdSupplier.getAsLong();
          }
        } finally {
          appLock.readLock().unlock();
        }
      }

      return accountId;
    });
  }

  /**
   * 账号合并事件处理，合并之后从缓存中删除被合并的缓存
   *
   * @param resAccountMergeEvent 账号合并事件
   *
   * @author spike.wang
   * @date 2024/3/22 15:46
   */
  @EventListener(ResAccountMergeEvent.class)
  public void onAccountMerge(ResAccountMergeEvent resAccountMergeEvent) {
    Collection<String> fromAccountIds = resAccountMergeEvent.getFromAccountIds();
    Set<Long> invalidAccountIdSet = fromAccountIds.stream().map(Long::parseLong).collect(Collectors.toSet());
    invalidAccountIdSet.add(Long.valueOf(resAccountMergeEvent.getToAccountId()));
    //账号被合并走了，从缓存中删除这些账号ID。这里不维护反向的Map，节省内存。账号合并是低频事件。
    List<Long> invalidedAccountIdList = new ArrayList<>(invalidAccountIdSet.size());
    this.accountIdCaching.asMap()
        .entrySet()
        .removeIf(entry -> {
          if (invalidAccountIdSet.contains(entry.getValue())) {
            invalidedAccountIdList.add(entry.getValue());
            return true;
          }
          return false;
        });
    log.info("账号匹配服务已完成账号合并事件处理，已清理缓存：{}", invalidedAccountIdList);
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
    Set<Long> invalidAppIdSet = fromAppIds.stream().map(Long::parseLong).collect(Collectors.toSet());
    invalidAppIdSet.add(Long.valueOf(resAppMergeEvent.getToAppId()));
    //应用被合并走了，从缓存中删除这些应用ID。这里不维护反向的Map，节省内存。应用合并是低频事件。
    List<Long> invalidedAccountIdList = new ArrayList<>(invalidAppIdSet.size());
    this.accountIdCaching.asMap()
        .entrySet()
        .removeIf(entry -> {
          if (invalidAppIdSet.contains(entry.getKey().appId())) {
            invalidedAccountIdList.add(entry.getValue());
            return true;
          }

          return false;
        });
    log.info("账号匹配服务已完成应用合并事件处理，已清理缓存：{}", invalidedAccountIdList);
  }

  /**
   * 应用删除事件处理。在流量过滤之后清理账号匹配缓存。这里监听应用删除事件就够了，账号删除事件不需要监听，账号删除必定在应用删除之后，二者重复了
   *
   * @param resAppDeleteEvent 应用删除事件
   *
   * @author spike.wang
   * @date 2024/4/15 16:29
   */
  @EventListener(ResAppDeleteEvent.class)
  public void onResAppDelete(ResAppDeleteEvent resAppDeleteEvent) {
    Collection<String> deleteAppIds = resAppDeleteEvent.getDeleteAppIds();
    Set<Long> invalidAppIdSet = deleteAppIds.stream().map(Long::parseLong).collect(Collectors.toSet());
    AtomicInteger accountIdCount = new AtomicInteger();
    this.accountIdCaching.asMap()
        .entrySet()
        .removeIf(entry -> {
          if (invalidAppIdSet.contains(entry.getKey().appId())) {
            accountIdCount.incrementAndGet();
            return true;
          }

          return false;
        });
    log.info("账号匹配服务已完成应用删除事件处理，已清理{}个账号匹配缓存", accountIdCount.get());
  }

  /**
   * 应用合并过程中账号合并开始，把这些应用都暂停新增账号
   *
   * @param resAppMergeAccountStartEvent 应用合并过程中的账号合并开始事件
   *
   * @author spike.wang
   * @date 2024/4/25 14:17
   */
  @EventListener(ResAppMergeAccountStartEvent.class)
  public void onResAppMergeAccountStart(ResAppMergeAccountStartEvent resAppMergeAccountStartEvent) {
    Collection<String> allAppIdList = resAppMergeAccountStartEvent.getAllAppIdList();
    for (String appId : allAppIdList) {
      Long appIdLong = Long.valueOf(appId);
      this.appLockCache.get(appIdLong, k -> new ReentrantReadWriteLock()).writeLock().lock();
    }
  }

  /**
   * 应用合并过程中账号合并结束，把这些应用都继续允许新增账号
   *
   * @param resAppMergeAccountEndEvent 应用合并过程中的账号合并结束事件
   *
   * @author spike.wang
   * @date 2024/4/25 14:17
   */
  @EventListener(ResAppMergeAccountEndEvent.class)
  public void onResAppMergeAccountEnd(ResAppMergeAccountEndEvent resAppMergeAccountEndEvent) {
    Collection<String> allAppIdList = resAppMergeAccountEndEvent.getAllAppIdList();
    for (String appId : allAppIdList) {
      Long appIdLong = Long.valueOf(appId);
      //使用getIfPresent是因为万一真的有意外，出现了没有在onResAppMergeAccountStart出现过的应用，也不会对着一个从未锁定的锁做解锁操作
      ReentrantReadWriteLock readWriteLock = this.appLockCache.getIfPresent(appIdLong);
      if (readWriteLock != null) {
        readWriteLock.writeLock().unlock();
      }
    }
  }
}
