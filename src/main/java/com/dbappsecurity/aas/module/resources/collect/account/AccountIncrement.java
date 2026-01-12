package com.dbappsecurity.aas.module.resources.collect.account;

import com.dbappsecurity.aas.module.resources.collect.common.AbsResIncrement;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * 账号资源增量缓存
 *
 * @author spike.wang
 * @ClassName AccountIncrement.java
 * @createTime 2024/3/21 9:43:00
 */
@Slf4j
public class AccountIncrement extends AbsResIncrement {

  /**
   * 账号资源ID
   */
  @Getter
  @Setter
  private Long accountId;

  /**
   * 应用ID，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugAppId;

  /**
   * 账号内容，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugAccountValue;

  /**
   * 最后活跃时间戳毫秒
   */
  private final AtomicLong activeTimestamp = new AtomicLong(0L);
  /**
   * 请求数据标签集合
   */
  private final Set<String> reqDataTagNameSet = ConcurrentHashMap.newKeySet();
  /**
   * 响应数据标签集合
   */
  private final Set<String> rspDataTagNameSet = ConcurrentHashMap.newKeySet();
  /**
   * 是否出境。取最后一次的值。(0-未出境 1-出境)
   */
  private Integer isDepartFrontier;
  /**
   * 是否出域。取最后一次的值。(0-未出域 1-出域)
   */
  private Integer isDepartSecurityDomain;
  /**
   * 是否有效账号。取最后一次的值。(0-否 1-是)
   */
  private Integer isValidLoginUser;


  public AccountIncrement(Long accountId) {
    this.accountId = accountId;
  }


  /**
   * 增加请求数据标签名称
   *
   * @param dataTagNames 数据标签名称
   *
   * @author spike.wang
   */
  public void addReqDataTagNames(Collection<String> dataTagNames) {
    addToSet(dataTagNames, this.reqDataTagNameSet);
  }

  /**
   * 增加返回数据标签名称
   *
   * @param dataTagNames 数据标签名称
   *
   * @author spike.wang
   */
  public void addRspDataTagNames(Collection<String> dataTagNames) {
    addToSet(dataTagNames, this.rspDataTagNameSet);
  }

  /**
   * 刷新活跃时间。取此账号的活跃时间与入参的活跃时间的最大值
   *
   * @param eventTime 审计日志的时间
   *
   * @author spike.wang
   */
  public void refreshActiveTime(Long eventTime) {
    if (eventTime != null) {
      long eventTimeMs = TimeUnit.MICROSECONDS.toMillis(eventTime);
      this.activeTimestamp.accumulateAndGet(eventTimeMs, Math::max);
    }
  }

  /**
   * 更新是否出境标识
   *
   * @param isDepartFrontier 是否出境(0-未出境 1-出境)
   *
   * @author spike.wang
   * @date 2024/3/18 20:07
   */
  public void updateDepartFrontier(Integer isDepartFrontier) {
    if (isDepartFrontier != null) {
      //内存中非空的情况下，确保不会被覆盖为空值
      this.isDepartFrontier = isDepartFrontier;
    }
  }

  /**
   * 更新是否出域标识
   *
   * @param isDepartSecurityDomain 是否出域(0-未出域 1-出域)
   *
   * @author spike.wang
   * @date 2024/3/18 20:08
   */
  public void updateDepartSecurityDomain(Integer isDepartSecurityDomain) {
    if (isDepartSecurityDomain != null) {
      //内存中非空的情况下，确保不会被覆盖为空值
      this.isDepartSecurityDomain = isDepartSecurityDomain;
    }
  }

  /**
   * 更新是否有效登录账户标识
   *
   * @param isValidLoginUser 是否有效账号(0-否 1-是)
   *
   * @author spike.wang
   * @date 2024/3/21 9:51
   */
  public void updateValidUser(Integer isValidLoginUser) {
    if (isValidLoginUser != null) {
      //内存中非空的情况下，确保不会被覆盖为空值
      this.isValidLoginUser = isValidLoginUser;
    }
  }


  /**
   * 与现有的账号资源合并，为入库做准备
   *
   * @param existingResAccount        表中已有的账号资源，不为空
   * @param resAccountLifeCycleConfig 账号资源生命周期打标配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccount 合并后生成的账号资源，非空字段用于入库
   *
   * @author spike.wang
   * @date 2024/3/13 0:38
   */
  public ResAccount mergeUpdateResAccount(ResAccount existingResAccount,
      ResAccountLifeCycleConfig resAccountLifeCycleConfig) {
    ResAccount resAccount = new ResAccount();
    resAccount.setAccountId(existingResAccount.getAccountId())
        .setUpdateTime(existingResAccount.getUpdateTime());

    this.setAccountId(Long.parseLong(existingResAccount.getAccountId()));

    resAccount.setReqDataTagName(this.mergeReqDataTagName(existingResAccount));

    resAccount.setRspDataTagName(this.mergeRspDataTagName(existingResAccount));

    resAccount.setLastActiveTime(this.mergeActiveTime(existingResAccount));

    LocalDateTime lastActiveTime = resAccount.getLastActiveTime();
    if (lastActiveTime == null) {
      lastActiveTime = existingResAccount.getLastActiveTime();
    }

    resAccount.setAccountLifeCycle(
        this.updateResLifeCycle(existingResAccount, lastActiveTime, resAccountLifeCycleConfig));

    resAccount.setLastReliveTime(
        this.updateLastReliveTime(existingResAccount, resAccount.getAccountLifeCycle(), lastActiveTime));

    //为空的情况下，不会拼接到update语句中
    resAccount.setIsDepartFrontier(this.isDepartFrontier);

    resAccount.setIsDepartSecurityDomain(this.isDepartSecurityDomain);

    resAccount.setIsValidLoginUser(this.isValidLoginUser);

    return resAccount;
  }


  /**
   * 合并新老数据的请求数据标签名
   *
   * @param fromResAccount 数据库中的账号资源
   *
   * @return java.lang.String 合并后的数据标签
   *
   * @author spike.wang
   * @date 2024/3/12 14:06
   */
  private String mergeReqDataTagName(ResAccount fromResAccount) {
    String existingReqDataTagName = fromResAccount.getReqDataTagName();

    return mergeJoinedSet(this.reqDataTagNameSet, existingReqDataTagName);
  }

  /**
   * 合并新老数据的响应标签名
   *
   * @param fromResAccount 数据库中的账号资源
   *
   * @return java.lang.String 合并后的响应标签，逗号隔开的列表
   *
   * @author spike.wang
   * @date 2024/3/12 14:13
   */
  private String mergeRspDataTagName(ResAccount fromResAccount) {
    String existingRspDataTagName = fromResAccount.getRspDataTagName();

    return mergeJoinedSet(this.rspDataTagNameSet, existingRspDataTagName);
  }

  /**
   * 合并新老数据的活跃时间，取此条账号的活跃时间和库中的活跃时间的最大值
   *
   * @param fromResAccount 数据库中的账号资源
   *
   * @return java.time.LocalDateTime 活跃时间的最大值
   *
   * @author spike.wang
   * @date 2024/3/12 14:15
   */
  private LocalDateTime mergeActiveTime(ResAccount fromResAccount) {
    return getNewestTime(this.activeTimestamp.get(), fromResAccount.getLastActiveTime());
  }

  /**
   * 更新账号的生命周期
   *
   * @param fromResAccount         库中的账号资源
   * @param lastActiveTime         缓存与库中合并之后的最后更新时间
   * @param accountLifeCycleConfig 账号生命周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum 计算出的生命周期，如果没有变化则为null
   *
   * @author spike.wang
   * @date 2024/3/12 14:46
   */
  private ResLifeCycleEnum updateResLifeCycle(ResAccount fromResAccount, LocalDateTime lastActiveTime,
      ResAccountLifeCycleConfig accountLifeCycleConfig) {
    Integer accountLifeCycleMarkPeriod = accountLifeCycleConfig.getAccountLifeCycleMarkPeriod();
    //旧的生命周期状态
    ResLifeCycleEnum oldLifeCycle = fromResAccount.getAccountLifeCycle();
    // 新的生命周期状态
    ResLifeCycleEnum lifeCycle = ResLifeCycleEnum.getLifeCycle(
        fromResAccount.getDiscoverTime(),
        lastActiveTime,
        fromResAccount.getLastReliveTime(),
        oldLifeCycle,
        accountLifeCycleMarkPeriod
    );

    if (lifeCycle == oldLifeCycle) {
      //生命周期没有变化，则不更新
      return null;
    } else {
      return lifeCycle;
    }
  }

  /**
   * 更新最后复活时间
   *
   * @param fromResAccount 被处理的库中的账号资源
   * @param newLifeCycle   计算出的新的生命周期枚举
   * @param lastActiveTime 最后活跃时间
   *
   * @return java.time.LocalDateTime 计算出的最后复活时间，如果不需要修改，则为null
   *
   * @author spike.wang
   * @date 2024/3/12 14:48
   */
  private LocalDateTime updateLastReliveTime(ResAccount fromResAccount, ResLifeCycleEnum newLifeCycle,
      LocalDateTime lastActiveTime) {
    // 如果当前生命周期为疑似下线，并且入库后的生命周期变成了复活，记录复活时间
    if (ResLifeCycleEnum.OFFLINE == fromResAccount.getAccountLifeCycle() && ResLifeCycleEnum.RELIVE == newLifeCycle) {
      return lastActiveTime;
    } else {
      return null;
    }
  }
}
