package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * @author stream.shen
 * @ClassName ResAccountMergeV2BO.java
 * @createTime 2023/8/21 20:38:00
 */
@Data
@Slf4j
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResAccountMergeBO extends ResAccount{

  private Set<String> accountIdSet;

  private String accountValue;

  private StringBuilder accountCommentBuilder;

  private Set<ResLifeCycleEnum> accountLifeCycleSet;

  private Set<String> appIdSet;

  private Set<String> reqDataTagNameSet;

  private Set<String> rspDataTagNameSet;

  private Set<Integer> isDepartFrontierSet;

  private Set<Integer> isDepartSecurityDomainSet;

  public ResAccountMergeBO() {
    this.accountIdSet = new HashSet<>();
    this.accountValue = StringPool.EMPTY;
    this.accountCommentBuilder  = new StringBuilder();
    this.accountLifeCycleSet = new HashSet<>();
    this.appIdSet = new HashSet<>();
    this.reqDataTagNameSet = new HashSet<>();
    this.rspDataTagNameSet = new HashSet<>();
    this.isDepartFrontierSet = new HashSet<>();
    this.isDepartSecurityDomainSet = new HashSet<>();
  }

  public ResAccountMergeBO add(ResAccount resAccount){
    if(resAccount == null){
      log.info("应用合并-账号合并-添加账号合并入参为null，忽略");
      return this;
    }

    if(CharSequenceUtil.isBlank(resAccount.getAccountValue())){
      log.info("应用合并-账号合并-添加账号合并写入账号字面量为空，忽略");
      return this;
    }

    if(CharSequenceUtil.isBlank(this.accountValue)){
      this.setAccountValue(resAccount.getAccountValue());
    }else if (!CharSequenceUtil.equals(this.accountValue,resAccount.getAccountValue())){
      log.info("应用合并-账号合并-添加的账号信息同已经缓存的账号字面量不同，忽略");
      return this;
    }


    this.accountIdSet.add(resAccount.getAccountId());

    if(CharSequenceUtil.isNotBlank(resAccount.getAccountComment())){
      this.accountCommentBuilder.append(resAccount.getAccountComment() + "\n");
    }

    this.accountLifeCycleSet.add(resAccount.getAccountLifeCycle());
    this.reqDataTagNameSet.addAll(CharSequenceUtil.split(resAccount.getReqDataTagName(), StringPool.COMMA, 0, true, true));
    this.rspDataTagNameSet.addAll(CharSequenceUtil.split(resAccount.getRspDataTagName(), StringPool.COMMA, 0, true, true));
    this.appIdSet.add(resAccount.getAppId());

    LocalDateTime discoverTime1 = this.getDiscoverTime();
    LocalDateTime discoverTime2 = resAccount.getDiscoverTime();
    if (discoverTime1 == null) {
      this.setDiscoverTime(discoverTime2);
    } else {
      if (discoverTime2 != null) {
        this.setDiscoverTime(discoverTime1.compareTo(discoverTime2) < 0 ? discoverTime1 : discoverTime2);
      }
    }

    LocalDateTime lastActiveTime1 = this.getLastActiveTime();
    LocalDateTime lastActiveTime2 = resAccount.getLastActiveTime();
    if (lastActiveTime1 == null) {
      this.setLastActiveTime(lastActiveTime2);
    } else {
      if (lastActiveTime2 != null) {
        this.setLastActiveTime(lastActiveTime1.compareTo(lastActiveTime2) < 0 ? lastActiveTime2 : lastActiveTime1);
      }
    }

    LocalDateTime lastReliveTime1 = this.getLastReliveTime();
    LocalDateTime lastReliveTime2 = resAccount.getLastReliveTime();
    if (lastReliveTime1 == null) {
      this.setLastReliveTime(lastReliveTime2);
    } else {
      if (lastReliveTime2 != null) {
        this.setLastReliveTime(lastReliveTime1.compareTo(lastReliveTime2) < 0 ? lastReliveTime2 : lastReliveTime1);
      }
    }

    this.isDepartFrontierSet.add(resAccount.getIsDepartFrontier());
    this.isDepartSecurityDomainSet.add(resAccount.getIsDepartSecurityDomain());

    return this;
  }

  public ResAccountMergeBO addAll(List<ResAccount> resAccounts) {
    if (CollectionUtil.isNotEmpty(resAccounts)) {
      for (ResAccount resAccount : resAccounts) {
        this.add(resAccount);
      }
    }
    return this;
  }

  public ResAccountMergeBO hookBeforeSave(){
    this.saveAccountLifeCycle();
    this.saveReqDataTagName();
    this.saveRspDataTagName();
    this.saveIsDepartFrontier();
    this.saveIsDepartSecurityDomain();
    this.saveAccountComment();
    return this;
  }

  /**
   * 合并资源生命周期，取优先级高的资源生命周期
   * <br>
   * 生命周期优先级为 活跃>复活>疑似下线>新发现
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/8/21 21:42
  */
  private void saveAccountLifeCycle() {
    if (this.accountLifeCycleSet.contains(ResLifeCycleEnum.ACTIVE)) {
      this.setAccountLifeCycle(ResLifeCycleEnum.ACTIVE);
    } else if (this.accountLifeCycleSet.contains(ResLifeCycleEnum.RELIVE)) {
      this.setAccountLifeCycle(ResLifeCycleEnum.RELIVE);
    } else if (this.accountLifeCycleSet.contains(ResLifeCycleEnum.OFFLINE)) {
      this.setAccountLifeCycle(ResLifeCycleEnum.OFFLINE);
    } else {
      this.setAccountLifeCycle(ResLifeCycleEnum.NEW);
    }
  }

  private void saveReqDataTagName() {
    this.setReqDataTagName(CharSequenceUtil.join(StringPool.COMMA, this.reqDataTagNameSet));
  }

  private void saveRspDataTagName() {
    this.setRspDataTagName(CharSequenceUtil.join(StringPool.COMMA, this.rspDataTagNameSet));
  }

  private void saveIsDepartFrontier() {
    if(this.isDepartFrontierSet.contains(0)){
      this.setIsDepartFrontier(0);
    }else {
      this.setIsDepartFrontier(1);
    }
  }

  private void saveIsDepartSecurityDomain() {
    if(this.isDepartSecurityDomainSet.contains(0)){
      this.setIsDepartFrontier(0);
    }else {
      this.setIsDepartFrontier(1);
    }
  }

  private void saveAccountComment(){
    this.setAccountComment(this.accountCommentBuilder.toString());
  }

}