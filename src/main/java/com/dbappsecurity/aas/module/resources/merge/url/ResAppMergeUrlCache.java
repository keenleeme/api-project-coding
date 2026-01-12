package com.dbappsecurity.aas.module.resources.merge.url;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResUrlMergeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

/**
 * 应用合并-URL合并业务类
 *
 * @author zhen.li
 * @ClassName ResAppMergeUrlCache.java
 * @createTime 2024/3/22 16:52:00
 */
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ResAppMergeUrlCache extends ResUrl {

  private final transient Lock sinkLock;

  @Getter(AccessLevel.PACKAGE)
  private final transient AtomicBoolean cacheAvailable;

  @Getter
  private final transient String urlPathCacheKey;

  @Getter
  private final transient Set<String> urlIdMergeSourceSet;

  private final transient Set<String> reqDataTagNameSet;

  private final transient Set<String> rspDataTagNameSet;

  private final transient AtomicLong urlVisitCounter;

  private final transient Set<ResLifeCycleEnum> apiLifeCycleSet;

  private final transient Set<String> urlTypeSet;

  private final transient Set<String> contentTypeSet;

  private final transient Set<String> sipSet;

  private final transient Set<String> rspCodeSet;

  private final transient Set<Integer> isDepartFrontierSet;

  private final transient Set<Integer> isDepartSecurityDomainSet;

  private final transient Set<Integer> isScanningAssetsSet;

  private final transient Set<String> urlSrcDomainSet;

  private final transient Set<String> urlDestDomainSet;

  private final transient AtomicLong urlNameJudgments;

  public ResAppMergeUrlCache(ResUrl resUrl) {
    this.sinkLock = new ReentrantLock();
    this.cacheAvailable = new AtomicBoolean(true);
    BeanUtils.copyProperties(resUrl, this);
    this.urlPathCacheKey = this.initUrlPathCacheKey();
    this.urlIdMergeSourceSet = this.initUrlIdMergeSourceSet();
    this.reqDataTagNameSet = this.initReqDataTagNameSet();
    this.rspDataTagNameSet = this.initRspDataTagNameSet();
    this.apiLifeCycleSet = this.initApiLifeCycleSet();
    this.urlTypeSet = this.initUrlTypeSet();
    this.contentTypeSet = this.initContentTypeSet();
    this.sipSet = this.initSipSet();
    this.rspCodeSet = this.initRspCodeSet();
    this.urlSrcDomainSet = this.initSrcDomainSet();
    this.urlDestDomainSet = this.initDestDomainSet();
    this.isDepartFrontierSet = this.initIsDepartFrontierSet();
    this.isDepartSecurityDomainSet = this.initIsDepartSecurityDomainSet();
    this.isScanningAssetsSet = this.initIsScanningAssetsSet();
    this.urlVisitCounter = this.initUrlVisitCounter();
    this.urlNameJudgments = new AtomicLong(-1);
  }

  /**
   * 加锁，如果当前对象被别的逻辑占用，则一直等待，直到锁释放
   *
   * @return boolean true - 当前对象可用，false - 当前对象已被其他逻辑标记为不可用
   *
   * @author zhen.li
   * @date 2024/3/25 14:31
   */
  boolean waitLock() {
    this.sinkLock.lock();

    boolean available = this.cacheAvailable.get();
    if (!available) {
      this.sinkLock.unlock();
    }

    return available;
  }

  private String initUrlPathCacheKey() {
    return ResAppMergeUrlCacheHolder.buildUrlPathCache(this.getApiPathSegments(), this.getApiParamConfig());
  }

  private Set<String> initUrlIdMergeSourceSet() {
    return new TreeSet<>();
  }

  private Set<String> initReqDataTagNameSet() {
    String reqDataTagName = this.getReqDataTagName();
    if (CharSequenceUtil.isNotEmpty(reqDataTagName)) {
      return new TreeSet<>(this.charSplit(reqDataTagName));
    }
    return new TreeSet<>();
  }

  private Set<String> initRspDataTagNameSet() {
    String rspDataTagName = this.getRspDataTagName();
    if (CharSequenceUtil.isNotEmpty(rspDataTagName)) {
      return new TreeSet<>(this.charSplit(rspDataTagName));
    }
    return new TreeSet<>();
  }

  private Set<ResLifeCycleEnum> initApiLifeCycleSet() {
    Set<ResLifeCycleEnum> set = new TreeSet<>();
    if (this.getApiLifeCycle() != null) {
      set.add(this.getApiLifeCycle());
    }
    return set;
  }

  private Set<String> initUrlTypeSet() {
    return new TreeSet<>(this.charSplit(this.getUrlType()));
  }

  private Set<String> initContentTypeSet() {
    return new TreeSet<>(this.charSplit(this.getUrlContentType()));
  }

  private Set<String> initSipSet() {
    return new TreeSet<>(this.charSplit(this.getSip()));
  }

  private Set<String> initRspCodeSet() {
    return new TreeSet<>(this.charSplit(this.getRspCode()));
  }

  private Set<String> initSrcDomainSet() {
    return new TreeSet<>(this.charSplit(this.getUrlSrcDomain()));
  }

  private Set<String> initDestDomainSet() {
    return new TreeSet<>(this.charSplit(this.getUrlDestDomain()));
  }

  private Set<Integer> initIsDepartFrontierSet() {
    Set<Integer> set = new TreeSet<>();
    if (this.getIsDepartFrontier() != null) {
      set.add(this.getIsDepartFrontier());
    }
    return set;
  }

  private Set<Integer> initIsDepartSecurityDomainSet() {
    Set<Integer> set = new TreeSet<>();
    if (this.getIsDepartSecurityDomain() != null) {
      set.add(this.getIsDepartSecurityDomain());
    }
    return set;
  }

  private Set<Integer> initIsScanningAssetsSet() {
    Set<Integer> set = new TreeSet<>();
    if (this.getIsScanningAssets() != null) {
      set.add(this.getIsScanningAssets());
    }
    return set;
  }

  private AtomicLong initUrlVisitCounter() {
    return new AtomicLong(this.getUrlVisitNum());
  }

  void releaseLock() {
    this.sinkLock.unlock();
  }

  public void combineResApi(ResUrl resUrl) {
    this.urlIdMergeSourceSet.add(resUrl.getUrlId());
    this.urlVisitCounter.addAndGet(resUrl.getUrlVisitNum());
    this.urlSrcDomainSet.addAll(this.charSplit(resUrl.getUrlSrcDomain()));
    this.urlDestDomainSet.addAll(this.charSplit(resUrl.getUrlDestDomain()));
    this.isDepartSecurityDomainSet.add(resUrl.getIsDepartSecurityDomain());
    this.isDepartFrontierSet.add(resUrl.getIsDepartFrontier());
    this.isScanningAssetsSet.add(resUrl.getIsScanningAssets());
    this.contentTypeSet.addAll(this.charSplit(resUrl.getUrlContentType()));
    this.urlTypeSet.addAll(this.charSplit(resUrl.getUrlType()));
    this.apiLifeCycleSet.add(resUrl.getApiLifeCycle());
    this.reqDataTagNameSet.addAll(this.charSplit(resUrl.getReqDataTagName()));
    this.rspDataTagNameSet.addAll(this.charSplit(resUrl.getRspDataTagName()));
    this.sipSet.addAll(this.charSplit(resUrl.getSip()));
    this.rspCodeSet.addAll(this.charSplit(resUrl.getRspCode()));
    this.updateUrlName(resUrl);
    this.updateDiscoverTime(resUrl);
    this.updateLastActiveTime(resUrl);
    this.updateLastReliveTime(resUrl);

  }

  private void updateUrlName(ResUrl resUrl) {
    if (CharSequenceUtil.isBlank(resUrl.getUrlName())) {
      return;
    }
    this.urlNameJudgments.accumulateAndGet(resUrl.getUrlVisitNum(), (left, right) -> {
      if (left < right) {
        this.setUrlName(resUrl.getUrlName());
        return right;
      }
      return left;
    });
  }

  private void updateDiscoverTime(ResUrl resUrl) {
    LocalDateTime discoverTime1 = this.getDiscoverTime();
    LocalDateTime discoverTime2 = resUrl.getDiscoverTime();
    if (discoverTime1 == null) {
      this.setDiscoverTime(discoverTime2);
    } else {
      if (discoverTime2 != null) {
        this.setDiscoverTime(discoverTime1.isBefore(discoverTime2) ? discoverTime1 : discoverTime2);
      }
    }
  }

  private void updateLastActiveTime(ResUrl resUrl) {
    LocalDateTime lastActiveTime1 = this.getLastActiveTime();
    LocalDateTime lastActiveTime2 = resUrl.getLastActiveTime();
    if (lastActiveTime1 == null) {
      this.setLastActiveTime(lastActiveTime2);
    } else {
      if (lastActiveTime2 != null) {
        this.setLastActiveTime(lastActiveTime1.isBefore(lastActiveTime2) ? lastActiveTime2 : lastActiveTime1);
      }
    }
  }

  private void updateLastReliveTime(ResUrl resUrl) {
    LocalDateTime lastReliveTime1 = this.getLastReliveTime();
    LocalDateTime lastReliveTime2 = resUrl.getLastReliveTime();
    if (lastReliveTime1 == null) {
      this.setLastReliveTime(lastReliveTime2);
    } else {
      if (lastReliveTime2 != null) {
        this.setLastReliveTime(lastReliveTime1.isBefore(lastReliveTime2) ? lastReliveTime2 : lastReliveTime1);
      }
    }
  }

  public void hookBeforeSave() {
    //在即将开始入库时，把合并对应关系通知出去。如果URL在此期间入库了，则此次入库的数据可能会丢失，此处难以处理，问题严重了再处理
    ResUrlMergeEvent resUrlMergeEvent = new ResUrlMergeEvent(this.urlIdMergeSourceSet, this.getUrlId());
    EventPublisher.publishEvent(resUrlMergeEvent);

    this.saveReqDataTagNameSet();
    this.saveRspDataTagNameSet();
    this.saveUrlVisitNum();
    this.saveApiLifeCycleSet();
    this.saveUrlTypeSet();
    this.saveContentTypeSet();
    this.saveRspCodeSet();
    this.saveUrlSrcDomainSet();
    this.saveUrlDestDomainSet();
    this.saveSipSet();
    this.saveRspCodeSet();
    this.saveIsDepartFrontierSet();
    this.saveIsDepartSecurityDomainSet();
    this.saveIsScanningAssetsSet();
  }

  private void saveReqDataTagNameSet() {
    this.setReqDataTagName(charJoin(this.reqDataTagNameSet));
  }

  private void saveRspDataTagNameSet() {
    this.setRspDataTagName(charJoin(this.rspDataTagNameSet));
  }

  private void saveUrlVisitNum() {
    this.setUrlVisitNum(this.urlVisitCounter.get());
  }

  private void saveApiLifeCycleSet() {
    ResLifeCycleEnum apiLifeCycle = ResLifeCycleEnum.NEW;
    if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.ACTIVE)) {
      apiLifeCycle =  ResLifeCycleEnum.ACTIVE;
    } else if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.RELIVE)) {
      apiLifeCycle =  ResLifeCycleEnum.RELIVE;
    } else if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.OFFLINE)) {
      apiLifeCycle =  ResLifeCycleEnum.OFFLINE;
    }
    this.setApiLifeCycle(apiLifeCycle);
  }

  private void saveUrlTypeSet() {
    this.setUrlType(charJoin(CollUtil.removeBlank(this.urlTypeSet)));
  }

  private void saveContentTypeSet() {
    this.setUrlContentType(charJoin(this.contentTypeSet));
  }

  private void saveRspCodeSet() {
    this.setRspCode(charJoin(this.rspCodeSet));
  }

  private void saveSipSet() {
    this.setSip(charJoin(this.sipSet));
  }

  private void saveUrlSrcDomainSet() {
    this.setUrlSrcDomain(charJoin(this.urlSrcDomainSet));
  }

  private void saveUrlDestDomainSet() {
    this.setUrlDestDomain(charJoin(this.urlDestDomainSet));
  }

  private void saveIsDepartFrontierSet() {
    this.setIsDepartFrontier(this.isDepartFrontierSet.contains(0) ? 0 : 1);
  }

  private void saveIsDepartSecurityDomainSet() {
    this.setIsDepartSecurityDomain(this.isDepartSecurityDomainSet.contains(0) ? 0 : 1);
  }

  private void saveIsScanningAssetsSet() {
    this.setIsScanningAssets(this.isScanningAssetsSet.contains(0) ? 0 : 1);
  }

  private List<String> charSplit(CharSequence charSequence) {
    return CharSequenceUtil.split(charSequence, StringPool.COMMA, 0, true, true);
  }

  private String charJoin(Collection<String> collection) {
    return CharSequenceUtil.join(StringPool.COMMA, collection);
  }

}
