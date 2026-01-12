package com.dbappsecurity.aas.module.resources.collect.app;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.event.AppCacheReadyEvent;
import com.dbappsecurity.aas.event.AppCacheUpdateAfterAppSplitEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.AppCacheUpdateAfterAppMergeEvent;
import com.dbappsecurity.aas.event.ResAppDefinitionChangeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationChildVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationVO;
import com.dbappsecurity.aas.module.resources.service.ResAppHashKeyRelationService;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 应用HashKey关系加载器 负责在服务启动时拉取全量应用与hashKey的对应关系配置
 */
@Slf4j
@Component
public class AppHashKeyLoader {

  private final ResAppHashKeyRelationService resAppHashKeyRelationService;

  /**
   * hashKey -> AppMatchInfo 的映射缓存 使用ConcurrentHashMap保证线程安全和高性能
   */
  private final ConcurrentHashMap<Long, AppMatchInfo> hashKeyToAppCache = new ConcurrentHashMap<>();

  /**
   * appId -> List<Long> hashKey集合的映射缓存，用于快速根据appId查找hashKey
   */
  private final ConcurrentHashMap<Long, List<Long>> appIdToHashKeysCache = new ConcurrentHashMap<>();


  public AppHashKeyLoader(ResAppHashKeyRelationService resAppHashKeyRelationService) {
    this.resAppHashKeyRelationService = resAppHashKeyRelationService;
  }

  /**
   * 服务启动时加载全量应用与hashKey关系配置
   */
  @EventListener(ApplicationStartedEvent.class)
  public void onApplicationStarted() {
    loadAppHashKeyRelations();
    // 发布缓存就绪事件，让kafka listener启动
    EventPublisher.publishEvent(new AppCacheReadyEvent(""));
  }

  private void loadAppHashKeyRelations() {
    log.info("应用匹配-开始加载全量应用与hashKey关系配置");
    long startTime = System.currentTimeMillis();

    try {
      // 清空现有缓存
      hashKeyToAppCache.clear();
      appIdToHashKeysCache.clear();

      // 分页加载全量数据
      loadAllHashKeyRelations();

      log.info("应用匹配-加载完成，共加载{}条关系，耗时{}ms",
          getCacheSize(), System.currentTimeMillis() - startTime);
    } catch (Exception e) {
      log.error("应用匹配-加载应用与hashKey关系配置失败", e);
    }
  }

  /**
   * 分页加载所有hashKey关系
   */
  private void loadAllHashKeyRelations() {
    // 加载无父级应用的数据
    Long minHashKey = Long.MIN_VALUE;
    Integer pageSize = 10000;
    List<ResAppHashKeyRelationVO> relationList;

    while (!(relationList = resAppHashKeyRelationService.getBaseMapper()
        .findResAppHashKeyRelationList(minHashKey, pageSize)).isEmpty()) {

      for (ResAppHashKeyRelationVO relation : relationList) {
        AppMatchInfo matchInfo = new AppMatchInfo();
        matchInfo.setAppId(relation.getAppId());
        matchInfo.setHashKey(relation.getHashKey());

        // 处理拆分应用列表
        if (relation.getHasChild()) {
          List<ResAppHashKeyRelationChildVO> resAppChildAppList = resAppHashKeyRelationService.getBaseMapper()
              .findResAppChildAppList(relation.getHashKey());
          if (CollectionUtil.isNotEmpty(resAppChildAppList)) {
            for (ResAppHashKeyRelationChildVO child : resAppChildAppList) {
              matchInfo.addSplitApp(child.getUrlPrefix(), child.getAppId());
            }
          }
        }
        hashKeyToAppCache.put(relation.getHashKey(), matchInfo);
        appIdToHashKeysCache.computeIfAbsent(relation.getAppId(), k -> new CopyOnWriteArrayList<>()).add(relation.getHashKey());
      }

      minHashKey = relationList.getLast().getHashKey();
    }

    // 加载有父级应用但父级无hashKey关联的数据
    minHashKey = Long.MIN_VALUE;
    List<ResAppHashKeyRelationVO> childRelationList;

    while (!(childRelationList = resAppHashKeyRelationService.getBaseMapper()
        .findResAppHashKeyRelationWithSrcAppList(minHashKey, pageSize)).isEmpty()) {

      for (ResAppHashKeyRelationVO relation : childRelationList) {
        AppMatchInfo matchInfo = new AppMatchInfo();
        matchInfo.setAppId(relation.getAppId());
        matchInfo.setHashKey(relation.getHashKey());

        hashKeyToAppCache.put(relation.getHashKey(), matchInfo);
        appIdToHashKeysCache.computeIfAbsent(relation.getAppId(), k -> new CopyOnWriteArrayList<>()).add(relation.getHashKey());
      }

      minHashKey = childRelationList.getLast().getHashKey();
    }
  }

  /**
   * 根据hashKey获取应用匹配信息
   */
  public AppMatchInfo getAppMatchInfo(Long hashKey) {
    return hashKeyToAppCache.get(hashKey);
  }

  /**
   * 监听应用定义变更事件，重新加载缓存
   */
  @EventListener(ResAppDefinitionChangeEvent.class)
  public void onAppDefinitionChange() {
    log.info("应用匹配-检测到应用定义变更后，重新加载缓存");
    loadAppHashKeyRelations();
  }

  /**
   * 监听应用拆分变更事件，更新缓存
   */
  @EventListener(AppCacheUpdateAfterAppSplitEvent.class)
  public void onAppSplitChange(AppCacheUpdateAfterAppSplitEvent event) {
    log.info("应用匹配-检测到应用拆分变更后，更新缓存");
    List<ResApp> newSplitApps = event.getNewSplitApps();
    if (CollectionUtil.isEmpty(newSplitApps)) {
      return;
    }

    for (ResApp splitApp : newSplitApps) {
      String splitSrcAppIdStr = splitApp.getSplitSrcAppId();
      if (CharSequenceUtil.isBlank(splitSrcAppIdStr)) {
        continue;
      }

      try {
        // 父级应用ID
        Long splitSrcAppId = Long.parseLong(splitSrcAppIdStr);
        // 新拆分出的应用ID
        Long splitAppId = Long.parseLong(splitApp.getAppId());
        // 拆分URL前缀
        String urlPrefix = splitApp.getUrlPrefix();

        // 遍历缓存找到父应用
        List<Long> hashKeys = appIdToHashKeysCache.get(splitSrcAppId);
        if (CollectionUtil.isNotEmpty(hashKeys)) {
          for (Long hashKey : hashKeys) {
            AppMatchInfo info = hashKeyToAppCache.get(hashKey);
            if (info != null) {
              info.addSplitApp(urlPrefix, splitAppId);
              log.debug("应用匹配-添加拆分应用至缓存: hashKey={}, parentAppId={}, splitAppId={}, urlPrefix={}",
                  info.getHashKey(), splitSrcAppId, splitAppId, urlPrefix);
            }
          }
        }
      } catch (Exception e) {
        log.error("应用匹配-应用ID转换失败: splitAppId={}, srcAppId={}",
            splitApp.getAppId(), splitSrcAppIdStr, e);
      }
    }
  }

  /**
   * 监听应用合并后，更新AppCache缓存
   *
   * @author zhen.li
   * @createTime 2025/11/27 15:50
   */
  @EventListener(AppCacheUpdateAfterAppMergeEvent.class)
  public void onAppMergeChange() {
    log.info("应用匹配-检测到应用拆分以及应用合并后，应用hash配置更新完成后，重新加载缓存");
  }

  /**
   * 更新缓存（用于新创建的应用）
   */
  public void updateCache(Long hashKey, AppMatchInfo matchInfo) {
      if (hashKey != null && matchInfo != null) {
          hashKeyToAppCache.put(hashKey, matchInfo);
          appIdToHashKeysCache.computeIfAbsent(matchInfo.getAppId(), k -> new CopyOnWriteArrayList<>()).add(hashKey);
          log.debug("应用匹配-更新本地缓存: hashKey={}, appId={}", hashKey, matchInfo.getAppId());
      }
  }
  
  /**
   * 检查缓存中是否存在指定hashKey
   */
  public boolean containsHashKey(Long hashKey) {
      return hashKeyToAppCache.containsKey(hashKey);
  }
  
  /**
   * 获取缓存大小
   */
  public int getCacheSize() {
      return hashKeyToAppCache.size();
  }
}
