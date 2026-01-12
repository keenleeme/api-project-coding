package com.dbappsecurity.aas.module.resources.collect.url;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.dbappsecurity.aas.event.ResUrlMergeEvent;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.service.ResApiUrlBridge;
import com.dbappsecurity.aas.module.resources.service.ResUrlService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * URL资源缓存入库服务
 *
 * @author spike.wang
 * @ClassName ResUrlIncrementPersistService.java
 * @createTime 2024/2/21 15:24:00
 */
@Slf4j
@Service
public class ResUrlIncrementPersistService {

  private final ResUrlService resUrlService;

  private final ResApiUrlBridge resApiUrlBridge;

  /**
   * URL转API的ID映射关系缓存
   */
  private final Cache<Long, Long> urlToApiMapping;

  /**
   * URL合并关系缓存
   */
  private final Cache<Long, Long> urlIdMergeMapping;


  public ResUrlIncrementPersistService(ResUrlService resUrlService,
      ResApiUrlBridge resApiUrlBridge) {
    this.resUrlService = resUrlService;
    this.resApiUrlBridge = resApiUrlBridge;
    this.urlToApiMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(UrlMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
    this.urlIdMergeMapping = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(UrlMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
  }

  /**
   * 入库单条URL增量缓存
   *
   * @param resUrlIncrement 待处理的URL缓存
   *
   * @return boolean true - 入库成功，false - 入库失败，可能URL被其他线程更新或数据已不存在
   *
   * @author spike.wang
   * @date 2024/3/13 1:22
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean persistResUrlIncrement(ResUrlIncrement resUrlIncrement) {
    Long urlId = resUrlIncrement.getUrlId();

    //入库时，可能URL资源已被其他线程引用，正在执行更新。此时申请超大信号量，如果申请成功，则认为锁定完成。如果等500ms依然锁定不了，则下次再试
    boolean lockSuccess;
    try {
      lockSuccess = resUrlIncrement.markForPersist(500L, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      log.warn("URL增量缓存入库等待缓存使用完毕时被中断，已忽略", e);
      Thread.currentThread().interrupt();
      lockSuccess = false;
    }

    if (!lockSuccess) {
      log.debug("URL {} 增量缓存入库时仍在使用", urlId);
      return false;
    }

    //查找库中的URL资源
    ResUrl existingResUrl = this.getResUrlById(urlId);
    if (existingResUrl == null) {
      //根据URL ID没找到URL资源，可能被转到了API，查找映射关系
      Long apiId = this.urlToApiMapping.getIfPresent(urlId);
      if (apiId != null) {
        log.info("URL增量缓存 {} 转移到API {} 入库", urlId, apiId);
        return this.resApiUrlBridge.persistUrlToApi(resUrlIncrement, apiId);
      }
      //根据URL ID没找到URL资源，下次循环再重试
      log.warn("URL入库时根据ID {} 未找到已有的URL资源", urlId);
      return false;
    }

    //把库中的URL与内存数据合并
    ResUrl mergedResUrl = resUrlIncrement.mergeUpdateResUrl(existingResUrl);

    UpdateWrapper<ResUrl> updateWrapper = new UpdateWrapper<ResUrl>()
        .eq(ResUrl.URL_ID, mergedResUrl.getUrlId())
        .eq(ResUrl.UPDATE_TIME, mergedResUrl.getUpdateTime());

    return this.resUrlService.update(mergedResUrl, updateWrapper);
  }


  /**
   * 根据URL ID获取已有的或者被合并的URL。查找时，先从数据库中找对应的URL，如果找不到，则从内存中找合并关系，再根据合并到的URL ID找对应的URL
   *
   * @param urlId URL ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResUrl 数据库中的URL，或者被合并之后的URL，如果找不到则为null
   *
   * @author spike.wang
   * @date 2024/3/18 11:52
   */
  private ResUrl getResUrlById(Long urlId) {
    //要搜索的URL被合并到了哪个URL ID
    Long urlIdBeforeUpdate = urlId;

    //检查过的ID列表，如果一个ID出现在了这里面，说明曾经检查过，不需要再检查了。避免合并关系出现循环
    Set<Long> checkedIdSet = new HashSet<>();
    ResUrl resUrl;
    do {
      // 根据URL ID找对应的URL资源，只要找到了则直接终止循环
      resUrl = this.resUrlService.getById(urlId);
      if (resUrl == null) {
        //记录下曾经出现过的API ID，避免循环
        checkedIdSet.add(urlId);
        //根据URL ID找他是不是被合并了，如果被合并了则找他对应哪条URL ID
        Long mergeToUrlId = this.urlIdMergeMapping.getIfPresent(urlId);
        if (mergeToUrlId != null && !checkedIdSet.contains(mergeToUrlId)) {
          //有合并记录，且没有循环的情况下，更新为合并到的ID，继续找
          urlId = mergeToUrlId;
        } else {
          //只有当待搜索的URL ID非空时，才进行下一轮搜索。如果根据当前的ID找不到URL资源，且没有合并记录，则直接终止搜索
          break;
        }
      }
    } while (resUrl == null);

    if (resUrl != null) {
      //找到了URL记录
      if (Objects.equals(urlIdBeforeUpdate, urlId)) {
        // 找到了URL记录且未发生合并（大部分情况，只需要打debug日志即可）
        log.debug("URL资源增量入库时根据ID {} 已找到对应的URL资源", urlIdBeforeUpdate);
      } else {
        // 找到了URL记录且发生了合并
        log.info("URL资源增量入库时ID {} 被合并到 {}", urlIdBeforeUpdate, urlId);
      }
    } else if (Objects.equals(urlIdBeforeUpdate, urlId)) {
      // URL没有发生合并，且没有找到URL记录
      log.warn("URL资源增量入库时根据ID {} 未找到对应的URL资源，且没有找到内存中的合并关系",
          urlIdBeforeUpdate);
    } else {
      // URL发生了合并，且没有找到URL记录
      log.warn(
          "URL资源增量入库时，根据ID {} 找到了合并到的新ID {}，但此ID在数据库中没有找到记录，"
              + "且内存中也没有找到更深一层的合并关系",
          urlIdBeforeUpdate, urlId);
    }

    return resUrl;
  }

  /**
   * URL转到API事件处理
   *
   * @param resUrlToApiEvent URL转到API的事件
   *
   * @author spike.wang
   * @date 2024/3/13 1:26
   */
  @EventListener(ResUrlToApiEvent.class)
  public void onResUrlToApi(ResUrlToApiEvent resUrlToApiEvent) {
    Map<String, String> urlApiIdMapping = resUrlToApiEvent.getUrlApiIdMapping();
    for (Entry<String, String> urlApiEntry : urlApiIdMapping.entrySet()) {
      String urlId = urlApiEntry.getKey();
      String apiId = urlApiEntry.getValue();
      this.urlToApiMapping.put(Long.valueOf(urlId), Long.valueOf(apiId));
    }
  }

  /**
   * URL合并事件处理，把合并前后的URL ID记录到内存中
   *
   * @param resUrlMergeEvent URL合并事件
   *
   * @author spike.wang
   * @date 2024/3/18 13:53
   */
  @EventListener(ResUrlMergeEvent.class)
  public void onResUrlMerge(ResUrlMergeEvent resUrlMergeEvent) {
    Collection<String> fromUrlIds = resUrlMergeEvent.getFromUrlIds();
    String toUrlId = resUrlMergeEvent.getToUrlId();
    Long toUrlIdLong = Long.valueOf(toUrlId);
    for (String fromUrlId : fromUrlIds) {
      Long fromUrlIdLong = Long.valueOf(fromUrlId);
      if (fromUrlIdLong.equals(toUrlIdLong)) {
        log.warn("URL合并事件中，{}同时出现在来源于目的中", fromUrlIdLong);
        continue;
      }
      this.urlIdMergeMapping.put(fromUrlIdLong, toUrlIdLong);
    }
  }
}
