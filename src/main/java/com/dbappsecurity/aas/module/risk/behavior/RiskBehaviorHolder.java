package com.dbappsecurity.aas.module.risk.behavior;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorRecord;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 行为风险资源持有器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorHolder.java
 * @createTime 2023/7/5 11:49:00
 */
@Slf4j
@Component
public class RiskBehaviorHolder {

  private final RiskBehaviorService riskBehaviorService;

  private final Lock riskBehaviorReadLock;

  private final Lock riskBehaviorWriteLock;

  private final LoadingCache<RiskBehaviorRecord,Long> riskBehaviorRecordLongCache;

  public RiskBehaviorHolder(RiskBehaviorService riskBehaviorService) {
    this.riskBehaviorService = riskBehaviorService;
    ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock();
    this.riskBehaviorReadLock = reentrantReadWriteLock.readLock();
    this.riskBehaviorWriteLock = reentrantReadWriteLock.writeLock();
    this.riskBehaviorRecordLongCache = Caffeine.newBuilder()
        .expireAfterAccess(10L, TimeUnit.MINUTES)
        .maximumSize(100_000L)
        .build(key -> {

          RiskBehavior riskBehavior = new QueryChainWrapper<>(this.riskBehaviorService.getBaseMapper())
              .select(RiskBehavior.RISK_BEHAVIOR_ID)
              .eq(RiskBehavior.POLICY_BEHAVIOR_ID,key.policyId())
              .apply(RiskBehavior.RISK_BEHAVIOR_BODY_INFO+" @> {0}::jsonb",key.riskBehaviorBodyInfo())
              .last(" LIMIT 1 ").one();
          if(riskBehavior == null){
            return null;
          }else {
            return Long.parseLong(riskBehavior.getRiskBehaviorId());
          }
        });
  }

  public Long get(RiskBehaviorRecord riskBehaviorRecord) {
    return this.riskBehaviorRecordLongCache.get(riskBehaviorRecord);
  }

  public void acquireReadLock() {
    this.riskBehaviorReadLock.lock();
  }

  public void releaseReadLock() {
    this.riskBehaviorReadLock.unlock();
  }

  public void acquireWriteLock() {
    this.riskBehaviorWriteLock.lock();
  }

  public void releaseWriteLock() {
    this.riskBehaviorWriteLock.unlock();
  }

}
