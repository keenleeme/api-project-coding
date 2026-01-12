package com.dbappsecurity.aas.module.resources.collect.account;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.dbappsecurity.aas.event.ResAccountMergeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 账号资源增量缓存持久化服务
 *
 * @author spike.wang
 * @ClassName AccountIncrementPersistService.java
 * @createTime 2024/3/21 14:01:00
 */
@Slf4j
@Service
public class AccountIncrementPersistService {


  private final ResAccountService resAccountService;

  /**
   * 账号ID合并缓存，缓存从哪个账号合并到哪个账号
   */
  private final Cache<Long, Long> accountIdMergeCache;


  public AccountIncrementPersistService(ResAccountService resAccountService) {
    this.resAccountService = resAccountService;
    this.accountIdMergeCache = Caffeine.newBuilder()
        //过期时间在匹配服务的过期时间基础上再加1小时，尽量保证最后一批缓存到的数据入库时能读到映射关系
        .expireAfterAccess(AccountMatchService.CACHE_EXPIRE_DURATION.plusHours(1L))
        .build();
  }


  /**
   * 入库单条账号增量缓存
   *
   * @param accountIncrement 待处理的账号缓存
   *
   * @return boolean true - 入库成功，false - 入库失败，可能账号被其他线程更新或数据已不存在
   *
   * @author spike.wang
   * @date 2024/3/13 1:22
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean persistResAccountIncrement(AccountIncrement accountIncrement) {
    Long accountId = accountIncrement.getAccountId();

    //入库时，可能账号资源已被其他线程引用，正在执行更新。此时申请超大信号量，如果申请成功，则认为锁定完成。如果等500ms依然锁定不了，则下次再试
    boolean lockSuccess;
    try {
      lockSuccess = accountIncrement.markForPersist(500L, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      log.warn("账号增量缓存入库等待缓存使用完毕时被中断，已忽略", e);
      Thread.currentThread().interrupt();
      lockSuccess = false;
    }

    if (!lockSuccess) {
      log.debug("账号 {} 增量缓存入库时仍在使用", accountId);
      return false;
    }

    //查找库中的账号资源或者被合并到的账号资源
    ResAccount existingResAccount = this.getResAccountById(accountId);
    if (existingResAccount == null) {
      //根据账号ID没找到账号资源，也没有更深一层的合并关系，本次放弃，下次再试
      log.warn("账号入库时根据ID {} 未找到已有的账号资源", accountId);
      //TODO 未找到的情况下，让匹配服务把此条失效掉重新拉取匹配，更新账号ID
      return false;
    }

    ResAccountLifeCycleConfig resAccountLifeCycleConfig = this.resAccountService.getAccountLifeCycleConfig();
    //把库中的账号与内存数据合并
    ResAccount mergedResAccount = accountIncrement.mergeUpdateResAccount(existingResAccount, resAccountLifeCycleConfig);

    UpdateWrapper<ResAccount> updateWrapper = new UpdateWrapper<ResAccount>()
        .eq(ResAccount.ACCOUNT_ID, mergedResAccount.getAccountId())
        .eq(ResAccount.UPDATE_TIME, mergedResAccount.getUpdateTime());

    return this.resAccountService.update(mergedResAccount, updateWrapper);
  }


  /**
   * 根据账号ID获取已有的或者被合并的账号。查找时，先从数据库中找对应的账号，如果找不到，则从内存中找合并关系，再根据合并到的账号ID找对应的账号
   *
   * @param accountId 账号ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccount 数据库中的账号，或者被合并之后的账号，如果找不到则为null
   *
   * @author spike.wang
   * @date 2024/3/18 11:52
   */
  private ResAccount getResAccountById(Long accountId) {
    //要搜索的账号被合并到了哪个账号ID
    Long accountIdBeforeUpdate = accountId;

    //检查过的ID列表，如果一个ID出现在了这里面，说明曾经检查过，不需要再检查了。避免合并关系出现循环
    Set<Long> checkedIdSet = new HashSet<>();
    ResAccount resAccount;
    do {
      // 根据账号ID找对应的账号资源，只要找到了则直接终止循环
      resAccount = this.resAccountService.getById(accountId);
      if (resAccount == null) {
        //记录下曾经出现过的API ID，避免循环
        checkedIdSet.add(accountId);
        //根据账号ID找他是不是被合并了，如果被合并了则找他对应哪条账号ID
        Long mergeToAccountId = this.accountIdMergeCache.getIfPresent(accountId);
        if (mergeToAccountId != null && !checkedIdSet.contains(mergeToAccountId)) {
          //有合并记录，且没有循环的情况下，更新为合并到的ID，继续找
          accountId = mergeToAccountId;
        } else {
          //只有当待搜索的账号ID非空时，才进行下一轮搜索。如果根据当前的ID找不到账号资源，且没有合并记录，则直接终止搜索
          break;
        }
      }
    } while (resAccount == null);

    if (resAccount != null) {
      //找到了账号记录
      if (Objects.equals(accountIdBeforeUpdate, accountId)) {
        // 找到了账号记录且未发生合并（大部分情况，只需要打debug日志即可）
        log.debug("账号资源增量入库时根据ID {} 已找到对应的账号资源", accountIdBeforeUpdate);
      } else {
        // 找到了账号记录且发生了合并
        log.info("账号资源增量入库时ID {} 被合并到 {}", accountIdBeforeUpdate, accountId);
      }
    } else if (Objects.equals(accountIdBeforeUpdate, accountId)) {
      // 账号没有发生合并，且没有找到账号记录
      log.warn("账号资源增量入库时根据ID {} 未找到对应的账号资源，且没有找到内存中的合并关系",
          accountIdBeforeUpdate);
    } else {
      // 账号发生了合并，且没有找到账号记录
      log.warn(
          "账号资源增量入库时，根据ID {} 找到了合并到的新ID {}，但此ID在数据库中没有找到记录，"
              + "且内存中也没有找到更深一层的合并关系",
          accountIdBeforeUpdate, accountId);
    }

    return resAccount;
  }

  /**
   * 账号合并事件处理，把合并前后的账号ID记录到内存中
   *
   * @param resAccountMergeEvent 账号合并事件
   *
   * @author spike.wang
   * @date 2024/3/18 13:53
   */
  @EventListener(ResAccountMergeEvent.class)
  public void onResAccountMerge(ResAccountMergeEvent resAccountMergeEvent) {
    Collection<String> fromAccountIds = resAccountMergeEvent.getFromAccountIds();
    String toAccountId = resAccountMergeEvent.getToAccountId();
    Long toAccountIdLong = Long.valueOf(toAccountId);
    for (String fromAccountId : fromAccountIds) {
      Long fromAccountIdLong = Long.valueOf(fromAccountId);
      if (fromAccountIdLong.equals(toAccountIdLong)) {
        log.warn("账号合并事件中，{}同时出现在合并来源与目的", fromAccountIdLong);
        continue;
      }
      this.accountIdMergeCache.put(fromAccountIdLong, toAccountIdLong);
    }
  }
}
