package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用合并业务类 用于将多个resApp合并为一个resApp
 *
 * @author stream.shen
 * @ClassName ResAppMergeBO.java
 * @createTime 2023/8/21 16:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResAppMergeBO extends ResApp {

  private Set<String> protoAppSet;

  private Set<String> appMainClassSet;

  private Set<String> appSubClassSet;

  private Set<ResLifeCycleEnum> appLifeCycleSet;

  private Set<ResStatusEnum> appStatusSet;

  private Set<String> appDestDomainSet;

  private Set<String> appSrcDomainSet;

  private Set<String> reqDataTagNameSet;

  private Set<String> rspDataTagNameSet;

  private Set<String> appIpPortSet;

  private Set<String> appIdSet;

  private Set<Integer> isDepartFrontierSet;

  private Set<Integer> isDepartSecurityDomainSet;

  private Set<Integer> isScanningAssetsSet;

  public ResAppMergeBO() {
    this.protoAppSet = new HashSet<>();
    this.appMainClassSet = new HashSet<>();
    this.appSubClassSet = new HashSet<>();
    this.appLifeCycleSet = new HashSet<>();
    this.appStatusSet = new HashSet<>();
    this.appDestDomainSet = new HashSet<>();
    this.appSrcDomainSet = new HashSet<>();
    this.reqDataTagNameSet = new HashSet<>();
    this.rspDataTagNameSet = new HashSet<>();
    this.appIpPortSet = new HashSet<>();
    this.appIdSet = new HashSet<>();
    this.isDepartFrontierSet = new HashSet<>();
    this.isDepartSecurityDomainSet = new HashSet<>();
    this.isScanningAssetsSet = new HashSet<>();
  }

  public ResAppMergeBO add(ResApp resApp) {
    if (resApp == null) {
      return this;
    }

    this.protoAppSet.addAll(CharSequenceUtil.split(resApp.getProtoApp(),StringPool.COMMA,0,true,true));
    this.appMainClassSet.addAll(CharSequenceUtil.split(resApp.getAppMainClass(), StringPool.COMMA, 0, true, true));
    this.appSubClassSet.addAll(CharSequenceUtil.split(resApp.getAppSubClass(), StringPool.COMMA, 0, true, true));
    this.appLifeCycleSet.add(resApp.getAppLifeCycle());
    this.appStatusSet.add(resApp.getAppStatus());
    this.appDestDomainSet.addAll(CharSequenceUtil.split(resApp.getAppDestDomain(), StringPool.COMMA, 0, true, true));
    this.appSrcDomainSet.addAll(CharSequenceUtil.split(resApp.getAppSrcDomain(), StringPool.COMMA, 0, true, true));
    this.reqDataTagNameSet.addAll(CharSequenceUtil.split(resApp.getReqDataTagName(), StringPool.COMMA, 0, true, true));
    this.rspDataTagNameSet.addAll(CharSequenceUtil.split(resApp.getRspDataTagName(), StringPool.COMMA, 0, true, true));
    this.appIpPortSet.addAll(CharSequenceUtil.split(resApp.getAppIpPortCommandStr(), StringPool.COMMA, 0, true, true));
    this.appIdSet.add(resApp.getAppId());

    LocalDateTime discoverTime1 = this.getDiscoverTime();
    LocalDateTime discoverTime2 = resApp.getDiscoverTime();
    if (discoverTime1 == null) {
      this.setDiscoverTime(discoverTime2);
    } else {
      if (discoverTime2 != null) {
        this.setDiscoverTime(discoverTime1.compareTo(discoverTime2) < 0 ? discoverTime1 : discoverTime2);
      }
    }

    LocalDateTime lastActiveTime1 = this.getLastActiveTime();
    LocalDateTime lastActiveTime2 = resApp.getLastActiveTime();
    if (lastActiveTime1 == null) {
      this.setLastActiveTime(lastActiveTime2);
    } else {
      if (lastActiveTime2 != null) {
        this.setLastActiveTime(lastActiveTime1.compareTo(lastActiveTime2) < 0 ? lastActiveTime2 : lastActiveTime1);
      }
    }

    LocalDateTime lastReliveTime1 = this.getLastReliveTime();
    LocalDateTime lastReliveTime2 = resApp.getLastReliveTime();
    if (lastReliveTime1 == null) {
      this.setLastReliveTime(lastReliveTime2);
    } else {
      if (lastReliveTime2 != null) {
        this.setLastReliveTime(lastReliveTime1.compareTo(lastReliveTime2) < 0 ? lastReliveTime2 : lastReliveTime1);
      }
    }

    this.setAppVisitNum(
        (this.getAppVisitNum() == null ? 0 : this.getAppVisitNum()) + (resApp.getAppVisitNum() == null ? 0
            : resApp.getAppVisitNum()));

    this.isDepartFrontierSet.add(resApp.getIsDepartFrontier());

    this.isDepartSecurityDomainSet.add(resApp.getIsDepartSecurityDomain());

    this.isScanningAssetsSet.add(resApp.getIsScanningAssets());

    return this;
  }

  public ResAppMergeBO addAll(List<ResApp> resApps) {
    if (CollectionUtil.isNotEmpty(resApps)) {
      for (ResApp resApp : resApps) {
        this.add(resApp);
      }
    }
    return this;
  }

  public ResAppMergeBO hookBeforeSave() {
    this.saveProtoApp();
    this.saveAppMainClass();
    this.saveAppSubClass();
    this.saveAppLifeCycle();
    this.saveAppStatus();
    this.saveAppDestDomain();
    this.saveAppSrcDomain();
    this.saveReqDataTagName();
    this.saveRspDataTagName();
    this.saveAppIpPort();
    this.saveIsDepartFrontier();
    this.saveIsDepartSecurityDomain();
    this.saveIsScanningAssets();
    return this;
  }

  private void saveProtoApp(){
    this.setProtoApp(CollUtil.join(this.protoAppSet, ","));
  }

  private void saveAppMainClass(){
    Iterator<String> iterator = this.appMainClassSet.iterator();
    if(iterator.hasNext()){
      this.setAppMainClass(iterator.next());
    }
  }

  private void saveAppSubClass(){
    Iterator<String> iterator = this.appSubClassSet.iterator();
    if(iterator.hasNext()){
      this.setAppSubClass(iterator.next());
    }  }

  private void saveAppLifeCycle() {
    if (this.appLifeCycleSet.contains(ResLifeCycleEnum.ACTIVE)) {
      this.setAppLifeCycle(ResLifeCycleEnum.ACTIVE);
    } else if (this.appLifeCycleSet.contains(ResLifeCycleEnum.RELIVE)) {
      this.setAppLifeCycle(ResLifeCycleEnum.RELIVE);
    } else if (this.appLifeCycleSet.contains(ResLifeCycleEnum.OFFLINE)) {
      this.setAppLifeCycle(ResLifeCycleEnum.OFFLINE);
    } else {
      this.setAppLifeCycle(ResLifeCycleEnum.NEW);
    }
  }

  private void saveAppStatus() {
    if (this.appStatusSet.contains(ResStatusEnum.PIVOTAL)) {
      this.setAppStatus(ResStatusEnum.PIVOTAL);
    } else if (this.appStatusSet.contains(ResStatusEnum.CONFIRMED)) {
      this.setAppStatus(ResStatusEnum.CONFIRMED);
    } else if (this.appStatusSet.contains(ResStatusEnum.UN_IMPORTANT)) {
      this.setAppStatus(ResStatusEnum.UN_IMPORTANT);
    } else {
      this.setAppStatus(ResStatusEnum.UNIDENTIFIED);
    }
  }

  private void saveAppDestDomain() {
    this.setAppDestDomain(CharSequenceUtil.join(StringPool.COMMA, this.appDestDomainSet));
  }

  private void saveAppSrcDomain() {
    this.setAppSrcDomain(CharSequenceUtil.join(StringPool.COMMA, this.appSrcDomainSet));
  }

  private void saveReqDataTagName() {
    this.setReqDataTagName(CharSequenceUtil.join(StringPool.COMMA, this.reqDataTagNameSet));
  }

  private void saveRspDataTagName() {
    this.setRspDataTagName(CharSequenceUtil.join(StringPool.COMMA, this.rspDataTagNameSet));
  }

  private void saveAppIpPort() {
    this.setAppIpPort("{"+CollectionUtil.join(this.appIpPortSet,StringPool.COMMA)+"}");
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

  private void saveIsScanningAssets() {
    if(this.isScanningAssetsSet.contains(0)) {
      this.setIsScanningAssets(0);
    } else {
      this.setIsScanningAssets(1);
    }
  }

}
