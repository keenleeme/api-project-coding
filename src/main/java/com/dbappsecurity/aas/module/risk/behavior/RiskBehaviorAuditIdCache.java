package com.dbappsecurity.aas.module.risk.behavior;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * 行为风险审计日志缓存类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorAuditIdCache.java
 * @createTime 2024/10/24 19:43:00
 */
@Slf4j
public class RiskBehaviorAuditIdCache {

  @Getter
  private final String riskBehaviorId;

  @Getter
  private final Set<Long> auditIdSet;

  private final Lock sinkLock;

  @Getter
  private final long cacheCreateTime;

  @Getter(AccessLevel.PACKAGE)
  private final AtomicBoolean cacheAvailable;

  public RiskBehaviorAuditIdCache(String riskBehaviorId) {
    this.riskBehaviorId = riskBehaviorId;
    this.auditIdSet = Collections.synchronizedSet(new HashSet<>());
    this.sinkLock = new ReentrantLock();
    this.cacheCreateTime = System.currentTimeMillis();
    this.cacheAvailable = new AtomicBoolean(true);
  }

  public void addAuditIdSet(Collection<Long> idSet) {
    this.auditIdSet.addAll(idSet);
  }

  void waitLock() {
    this.sinkLock.lock();

    boolean available = this.cacheAvailable.get();
    if (!available) {
      this.sinkLock.unlock();
    }
  }

  void releaseLock(){
    this.sinkLock.unlock();
  }

}
