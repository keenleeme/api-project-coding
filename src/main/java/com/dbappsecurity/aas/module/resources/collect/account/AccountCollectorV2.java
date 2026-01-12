package com.dbappsecurity.aas.module.resources.collect.account;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.AccountCollectingConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * 账号资源收集
 *
 * @author spike.wang
 * @ClassName AccountCollectorV2.java
 * @createTime 2024/3/21 13:51:00
 */
@Slf4j
@Component
public class AccountCollectorV2 {

  private final AccountMatchService accountMatchService;

  private final ResAccountService resAccountService;

  private final AccountCollectingConfig accountCollectingConfig;

  private final AccountIncrementCache accountIncrementCache;

  public AccountCollectorV2(AccountMatchService accountMatchService, ResAccountService resAccountService,
      AppConfig appConfig, AccountIncrementCache accountIncrementCache) {
    this.accountMatchService = accountMatchService;
    this.resAccountService = resAccountService;
    this.accountIncrementCache = accountIncrementCache;
    this.accountCollectingConfig = appConfig.getAccountCollecting();
  }


  /**
   * 收集账号资源
   *
   * @param auditLogEvent 审计日志
   *
   * @return java.lang.Long 账号ID
   *
   * @author spike.wang
   * @date 2024/3/13 10:22
   */
  public Long collectAccount(AuditLogEvent auditLogEvent, String appId) {
    if (Boolean.FALSE.equals(this.accountCollectingConfig.getEnable())) {
      //收集开关关闭
      return null;
    }

    String loginUser = auditLogEvent.getLoginUser();
    if (CharSequenceUtil.isBlank(loginUser)) {
      log.debug("审计日志{}的账号为空，跳过账号资源收集", auditLogEvent.getAuditId());
      return null;
    }

    if (appId == null) {
      log.debug("审计日志{}的应用ID为空，跳过账号资源收集", auditLogEvent.getAuditId());
      return null;
    }

    //去除账号中的空字符
    loginUser = loginUser.replace("\0", "");
    auditLogEvent.setLoginUser(loginUser);

    //匹配账号，获取增量数据
    AccountIncrement accountIncrement;
    try {
      accountIncrement = this.getAccountIncrement(auditLogEvent, appId);
    } catch (Exception e) {
      log.warn("审计日志{}的账号资源收集出现异常", auditLogEvent.getAuditId(), e);
      return null;
    }

    //根据审计日志更新账号缓存
    try {
      this.updateAccountByLog(accountIncrement, auditLogEvent);
      accountIncrement.setDebugAppId(appId);
      accountIncrement.setDebugAccountValue(loginUser);
    } catch (Exception e) {
      log.warn("内存中更新账号资源增量缓存{}时出错", accountIncrement.getAccountId(), e);
    } finally {
      auditLogEvent.setAccountId(accountIncrement.getAccountId() == null ? null : accountIncrement.getAccountId().toString());
      accountIncrement.release();
    }

    return accountIncrement.getAccountId();
  }


  /**
   * 匹配并获取账号增量缓存。如果不存在则立即入库
   *
   * @param auditLogEvent 审计日志
   * @param appId         应用ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.account.AccountIncrement 账号增量缓存
   *
   * @author spike.wang
   * @date 2024/3/13 10:29
   */
  private AccountIncrement getAccountIncrement(AuditLogEvent auditLogEvent, String appId) {
    long appIdLong = Long.parseLong(appId);
    String loginUser = auditLogEvent.getLoginUser();

    //线程安全操作：根据应用ID、账号匹配账号ID，如果内存和库中都找不到，则立即入库账号资源。如果有异常则直接抛到上层
    Long accountId;
    try {
      accountId = this.accountMatchService.matchOrAddAccount(appIdLong, loginUser, () -> {
        ResAccount resAccount = this.buildResAccount(auditLogEvent, appId);

        return Long.parseLong(resAccount.getAccountId());
      });
    } catch (DuplicateKeyException e) {
      //可能出现在应用合并的场景下，正在合并的过程中，新合并出来的应用的账号一边入库，账号资源收集一边在发现新账号
      log.info("账号收集逻辑入库新数据出现重复，可能正在并发修改，主动重新加载账号缓存尝试自愈。异常描述：{}",
          e.getCause().getMessage());
      //此条应用和账号的匹配缓存删除，重新从数据库中拉取对应的数据进行匹配
      this.accountMatchService.invalidateCache(appIdLong, loginUser);
      accountId = this.accountMatchService.matchAccount(appIdLong, loginUser);
      if (accountId == null) {
        //再次匹配结果依然为空，可能应用在此期间又被合并走了，这种情况需要重新走应用匹配，几率很小，问题多了再处理
        throw e;
      }
    }

    return this.accountIncrementCache.get(accountId);
  }

  /**
   * 根据审计日志信息构建账号资源对象
   *
   * @param auditLogEvent 审计日志
   * @param appId         应用ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccount 生成并入库的账号资源
   *
   * @author spike.wang
   * @date 2024/3/13 10:55
   */
  private ResAccount buildResAccount(AuditLogEvent auditLogEvent, String appId) {
    // 构建账号资源对象
    ResAccount resAccount = new ResAccount()
        .setAccountValue(auditLogEvent.getLoginUser())
        .setAccountLifeCycle(ResLifeCycleEnum.NEW)
        .setAppId(appId)
        .setDiscoverTime(auditLogEvent.getLogLocalTime())
        .setLastActiveTime(auditLogEvent.getLogLocalTime())
        .setReqDataTagName(
            Optional.ofNullable(CollUtil.join(auditLogEvent.getReqDataTagNameAll(), StringPool.COMMA)).orElse(""))
        .setRspDataTagName(
            Optional.ofNullable(CollUtil.join(auditLogEvent.getRspDataTagNameAll(), StringPool.COMMA)).orElse(""))
        .setIsDepartFrontier(auditLogEvent.getIsDepartFrontier())
        .setIsDepartSecurityDomain(auditLogEvent.getIsDepartSecurityDomain());
    // 判断账号资源是否为有效账号，如果 is_valid_login_user = 0 且 初次入库，则不是有效账号
    // 如果getIsValidLoginUser为空，则说明在消费以前的旧数据，认为是有效账号
    if (auditLogEvent.getIsValidLoginUser() != null && auditLogEvent.getIsValidLoginUser() == 0) {
      resAccount.setIsValidLoginUser(0);
    }

    this.resAccountService.save(resAccount);

    return resAccount;
  }


  /**
   * 根据审计日志信息更新账号缓存
   *
   * @param accountIncrement 账号增量缓存
   * @param auditLogEvent    审计日志
   *
   * @author spike.wang
   * @date 2024/3/13 10:56
   */
  private void updateAccountByLog(AccountIncrement accountIncrement, AuditLogEvent auditLogEvent) {
    accountIncrement.refreshActiveTime(auditLogEvent.getEventTime());

    accountIncrement.addReqDataTagNames(auditLogEvent.getReqDataTagNameAll());

    accountIncrement.addRspDataTagNames(auditLogEvent.getRspDataTagNameAll());

    //是否出境 （sip和dip有且仅有一个不在境内） 0表示未出境 1表示出境
    accountIncrement.updateDepartFrontier(auditLogEvent.getIsDepartFrontier());
    //是否出域 （sip和dip有且仅有一个不在安全域内） 0表示未出域 1表示出域
    accountIncrement.updateDepartSecurityDomain(auditLogEvent.getIsDepartSecurityDomain());
    //是否是有效登录账户标识，如果 is_valid_login_user = 1，则是有效账号
    //如果getIsValidLoginUser为空，则说明是以前的旧数据，也认为是有效账号
    if (auditLogEvent.getIsValidLoginUser() == null || auditLogEvent.getIsValidLoginUser() == 1) {
      accountIncrement.updateValidUser(1);
    }
  }
}
