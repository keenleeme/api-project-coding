package com.dbappsecurity.aas.module.risk.fragility.collect.v2;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityRecord;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityService;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 脆弱性风险资源持有器
 *
 * @author zhen.li
 * @ClassName RiskFragilityHolder.java
 * @date 2023/8/21 13:59
 */
@Slf4j
@Component
public class RiskFragilityHolder {

  private final RiskFragilityService riskFragilityService;

  private final Lock riskFragilityReadLock;

  private final Lock riskFragilityWriteLock;

  private final LoadingCache<RiskFragilityRecord,Long> riskFragilityRecordLongLoadingCache;

  public RiskFragilityHolder(RiskFragilityService riskFragilityService) {
    this.riskFragilityService = riskFragilityService;
    ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock();
    this.riskFragilityReadLock = reentrantReadWriteLock.readLock();
    this.riskFragilityWriteLock = reentrantReadWriteLock.writeLock();
    this.riskFragilityRecordLongLoadingCache = Caffeine.newBuilder()
        .expireAfterAccess(10L, TimeUnit.MINUTES)
        .maximumSize(100_000L)
        .build(key -> {
          RiskFragility riskFragility = new LambdaQueryChainWrapper<>(this.riskFragilityService.getBaseMapper())
              .eq(RiskFragility::getApiId, key.apiId()).eq(RiskFragility::getPolicyFragilityId, key.policyId())
              .last(" LIMIT 1 ").one();
          if(riskFragility == null){
            return null;
          }else {
            return Long.parseLong(riskFragility.getRiskFragilityId());
          }
        });
  }

  public Long get(RiskFragilityRecord riskFragilityRecord) {
    return this.riskFragilityRecordLongLoadingCache.get(riskFragilityRecord);
  }

  public void acquireReadLock() {
    this.riskFragilityReadLock.lock();
  }

  public void releaseReadLock() {
    this.riskFragilityReadLock.unlock();
  }

  public void acquireWriteLock() {
    this.riskFragilityWriteLock.lock();
  }

  public void releaseWriteLock() {
    this.riskFragilityWriteLock.unlock();
  }

}
