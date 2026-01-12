package com.dbappsecurity.aas.module.resources.merge;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter.Feature;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.agkn.hll.HLL;
import org.springframework.beans.BeanUtils;

/**
 * 应用合并-API合并业务类
 *
 * @author stream.shen
 * @ClassName ResApiMergeBO.java
 * @createTime 2023/8/22 16:08:00
 */
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ResAppMergeApiCache extends ResApi {

  private final transient Lock sinkLock;

  @Getter
  private final transient AtomicLong combineCounter;

  @Getter
  private final transient String apiPathCacheKey;

  @Getter
  private final transient Set<String> apiIdMergeSourceSet;

  private final transient Set<ApiClassEnum> apiClassSet;

  private final transient Set<String> reqDataTagNameSet;

  private final transient Set<String> rspDataTagNameSet;

  private final transient AtomicLong apiVisitCounter;

  private final transient Set<ResLifeCycleEnum> apiLifeCycleSet;

  private final transient Set<String> apiTypeSet;

  private final transient Set<String> contentTypeSet;

  private final transient Set<Integer> isDepartFrontierSet;

  private final transient Set<Integer> isDepartSecurityDomainSet;

  private final transient Set<String> apiSrcDomainSet;

  private final transient Set<String> apiDestDomainSet;

  private final transient AtomicLong apiRiskFragilityCounter;

  private transient Map<String, HLL> dataTagDataHLLMapping;

  private transient AtomicLong apiNameJudgments;

  @Getter
  private transient ResApiDataTagHitLog resApiDataTagHitLog;

  @Getter(AccessLevel.PACKAGE)
  private final transient AtomicBoolean cacheAvailable;

  public ResAppMergeApiCache() {
    this.apiPathCacheKey = StringPool.EMPTY;
    this.apiClassSet = new TreeSet<>();
    this.combineCounter = new AtomicLong(0);
    this.sinkLock = new ReentrantLock();
    this.cacheAvailable = new AtomicBoolean(true);
    this.apiIdMergeSourceSet = new TreeSet<>();
    this.reqDataTagNameSet = new TreeSet<>();
    this.rspDataTagNameSet = new TreeSet<>();
    this.apiLifeCycleSet = new TreeSet<>();
    this.apiTypeSet = new TreeSet<>();
    this.contentTypeSet = new TreeSet<>();
    this.apiSrcDomainSet = new TreeSet<>();
    this.apiDestDomainSet = new TreeSet<>();
    this.isDepartFrontierSet = new TreeSet<>();
    this.isDepartSecurityDomainSet = new TreeSet<>();
    this.dataTagDataHLLMapping = new ConcurrentHashMap<>();
    this.apiVisitCounter = new AtomicLong(0);
    this.apiNameJudgments = new AtomicLong(-1);
    this.apiRiskFragilityCounter = new AtomicLong(0);
  }
  
  public ResAppMergeApiCache(ResApi resApi,ResApiDataTagHitLog resApiDataTagHitLog){
    BeanUtils.copyProperties(resApi, this);
    this.apiClassSet = this.initApiClassSet();
    this.apiPathCacheKey = this.initApiPathCacheKey();
    this.combineCounter = new AtomicLong(1);
    this.sinkLock = new ReentrantLock();
    this.cacheAvailable = new AtomicBoolean(true);
    this.apiIdMergeSourceSet = this.initApiIdMergeSourceSet();
    this.reqDataTagNameSet = this.initReqDataTagNameSet();
    this.rspDataTagNameSet = this.initRspDataTagNameSet();
    this.apiLifeCycleSet = this.initApiLifeCycleSet();
    this.apiTypeSet = this.initApiTypeSet();
    this.contentTypeSet = this.initContentTypeSet();
    this.apiSrcDomainSet = this.initSrcDomainSet();
    this.apiDestDomainSet = this.initDestDomainSet();
    this.isDepartFrontierSet = this.initIsDepartFrontierSet();
    this.isDepartSecurityDomainSet = this.initIsDepartSecurityDomainSet();
    this.resApiDataTagHitLog = resApiDataTagHitLog;
    this.apiRiskFragilityCounter = new AtomicLong(OptionalLong.of(resApi.getApiRiskFragilityCount()).orElse(0));
    try {
      this.dataTagDataHLLMapping = this.initDataTagDataHLLMapping(resApiDataTagHitLog);
    }catch (Exception e){
      log.warn("读取API去重数据HLL失败，已忽略，从零开始统计", e);
      this.dataTagDataHLLMapping = new ConcurrentHashMap<>();
    }
    this.apiVisitCounter = this.initApiVisitCounter();
    this.apiNameJudgments = new AtomicLong(-1);
  }
  public void combineResApi(ResApi resApi,ResApiDataTagHitLog resApiDataTagHitLog) {
    this.combineCounter.incrementAndGet();
    this.apiIdMergeSourceSet.add(resApi.getApiId());
    this.apiVisitCounter.addAndGet(resApi.getApiVisitNum());
    this.apiClassSet.add(resApi.getApiClass());
    this.apiSrcDomainSet.addAll(CharSequenceUtil.split(resApi.getApiSrcDomain(),StringPool.COMMA,0,true,true));
    this.apiDestDomainSet.addAll(CharSequenceUtil.split(resApi.getApiDestDomain(),StringPool.COMMA,0,true,true));
    this.isDepartSecurityDomainSet.add(resApi.getIsDepartSecurityDomain());
    this.isDepartFrontierSet.add(resApi.getIsDepartFrontier());
    this.contentTypeSet.addAll(CharSequenceUtil.split(resApi.getApiContentType(), StringPool.COMMA,0,true,true));
    this.apiTypeSet.addAll(CharSequenceUtil.split(resApi.getApiType(), StringPool.COMMA,0,true,true));
    this.apiLifeCycleSet.add(resApi.getApiLifeCycle());
    this.reqDataTagNameSet.addAll(CharSequenceUtil.split(resApi.getReqDataTagName(), StringPool.COMMA,0,true,true));
    this.rspDataTagNameSet.addAll(CharSequenceUtil.split(resApi.getRspDataTagName(), StringPool.COMMA,0,true,true));
    if(resApiDataTagHitLog != null){
      this.addApiDataTagData(resApiDataTagHitLog.getResApiDataTagHitDetail());
    }
    this.updateApiName(resApi);
    this.updateDiscoverTime(resApi);
    this.updateLastActiveTime(resApi);
    this.updateLastReliveTime(resApi);
    this.updateApiRiskFragilityCount(resApi);
  }

  private void updateApiRiskFragilityCount(ResApi resApi){
    long count = OptionalLong.of(resApi.getApiRiskFragilityCount()).orElse(0);
    this.apiRiskFragilityCounter.accumulateAndGet(count, NumberUtil::max);
  }

  private void updateDiscoverTime(ResApi resApi){
    LocalDateTime discoverTime1 = this.getDiscoverTime();
    LocalDateTime discoverTime2 = resApi.getDiscoverTime();
    if (discoverTime1 == null) {
      this.setDiscoverTime(discoverTime2);
    } else {
      if (discoverTime2 != null) {
        this.setDiscoverTime(discoverTime1.compareTo(discoverTime2) < 0 ? discoverTime1 : discoverTime2);
      }
    }
  }

  private void updateLastActiveTime(ResApi resApi){
    LocalDateTime lastActiveTime1 = this.getLastActiveTime();
    LocalDateTime lastActiveTime2 = resApi.getLastActiveTime();
    if (lastActiveTime1 == null) {
      this.setLastActiveTime(lastActiveTime2);
    } else {
      if (lastActiveTime2 != null) {
        this.setLastActiveTime(lastActiveTime1.compareTo(lastActiveTime2) < 0 ? lastActiveTime2 : lastActiveTime1);
      }
    }
  }

  private void updateLastReliveTime(ResApi resApi){
    LocalDateTime lastReliveTime1 = this.getLastReliveTime();
    LocalDateTime lastReliveTime2 = resApi.getLastReliveTime();
    if (lastReliveTime1 == null) {
      this.setLastReliveTime(lastReliveTime2);
    } else {
      if (lastReliveTime2 != null) {
        this.setLastReliveTime(lastReliveTime1.compareTo(lastReliveTime2) < 0 ? lastReliveTime2 : lastReliveTime1);
      }
    }
  }

  private void updateApiName(ResApi resApi){

    if(CharSequenceUtil.isBlank(resApi.getApiName())){
      return;
    }

    this.apiNameJudgments.accumulateAndGet(resApi.getApiVisitNum(),(left, right) -> {
      if(left < right){
        this.setApiName(resApi.getApiName());
        return right;
      }else {
        return left;
      }
    });
  }

  public void addApiDataTagData(String dataTagHitDetailStr){
    if(!JSON.isValidObject(dataTagHitDetailStr)){
      return;
    }

    JSONObject detailObj = JSON.parseObject(dataTagHitDetailStr);
    for (String tagKey : detailObj.keySet()) {
      byte[] hllBytes = detailObj.getBytes(tagKey);
      HLL hll1 = HLL.fromBytes(hllBytes);
      HLL hll2 = this.dataTagDataHLLMapping.get(tagKey);
      if(hll2 == null){
        this.dataTagDataHLLMapping.put(tagKey,hll1);
      }else {
        hll2.union(hll1);
        this.dataTagDataHLLMapping.put(tagKey,hll2);
      }
    }
  }

  private Set<String> initSrcDomainSet(){
    return new TreeSet<>(CharSequenceUtil.split(this.getApiSrcDomain(), StringPool.COMMA, 0, true, true));
  }
  private Set<String> initDestDomainSet(){
    return new TreeSet<>(CharSequenceUtil.split(this.getApiDestDomain(), StringPool.COMMA, 0, true, true));
  }

  private Set<ApiClassEnum> initApiClassSet(){
    Set<ApiClassEnum> set = new TreeSet<>();
    if(this.getApiClass() != null){
      set.add(this.getApiClass());
    }
    return set;
  }

  private String initApiPathCacheKey(){
    return ResAppMergeApiCacheHolder.buildApiPathCache(this.getApiPathSegments(),this.getApiParamConfig());
  }

  private Set<String> initApiIdMergeSourceSet(){
    return new TreeSet<>();
  }

  private Set<ResLifeCycleEnum> initApiLifeCycleSet(){
    Set<ResLifeCycleEnum> set = new TreeSet<>();
    if(this.getApiLifeCycle() != null){
      set.add(this.getApiLifeCycle());
    }
    return set;
  }

  private Set<Integer> initIsDepartFrontierSet(){
    Set<Integer> set = new TreeSet<>();
    if(this.getIsDepartFrontier() != null){
      set.add(this.getIsDepartFrontier());
    }
    return set;
  }

  private Set<Integer> initIsDepartSecurityDomainSet(){
    Set<Integer> set = new TreeSet<>();
    if(this.getIsDepartSecurityDomain() != null){
      set.add(this.getIsDepartSecurityDomain());
    }
    return set;
  }

  private Set<String> initReqDataTagNameSet() {
    String reqDataTagName = this.getReqDataTagName();
    if (CharSequenceUtil.isNotEmpty(reqDataTagName)) {
      List<String> dataTagNameList = CharSequenceUtil.split(reqDataTagName, ',',0,true,true);
      return new TreeSet<>(dataTagNameList);
    } else {
      return new TreeSet<>();
    }
  }

  private Set<String> initRspDataTagNameSet() {
    String rspDataTagName = this.getRspDataTagName();
    if (CharSequenceUtil.isNotEmpty(rspDataTagName)) {
      List<String> dataTagNameList = CharSequenceUtil.split(rspDataTagName, ',',0,true,true);
      return new TreeSet<>(dataTagNameList);
    } else {
      return new TreeSet<>();
    }
  }

  private AtomicLong initApiVisitCounter() {
    return new AtomicLong(this.getApiVisitNum());
  }

  private Map<String, HLL> initDataTagDataHLLMapping(ResApiDataTagHitLog resApiDataTagHitLog) {
    ConcurrentHashMap<String, HLL> hllMapping = new ConcurrentHashMap<>();
    if (resApiDataTagHitLog == null) {
      return hllMapping;
    }
    String resApiDataTagHitDetail = resApiDataTagHitLog.getResApiDataTagHitDetail();
    if (!JSON.isValidObject(resApiDataTagHitDetail)) {
      resApiDataTagHitLog.setResApiDataTagHitDetail(null);
      return hllMapping;
    }
    JSONObject detailObj = JSON.parseObject(resApiDataTagHitDetail);
    for (String tagKey : detailObj.keySet()) {
      byte[] hllBytes = detailObj.getBytes(tagKey);
      HLL hll = HLL.fromBytes(hllBytes);
      hllMapping.put(tagKey, hll);
    }

    return hllMapping;
  }

  private Set<String> initContentTypeSet() {
    List<String> contentTypeList = CharSequenceUtil.split(this.getApiContentType(), ',',0,true,true);

    return new TreeSet<>(contentTypeList);
  }

  private Set<String> initApiTypeSet() {
    List<String> apiTypeList = CharSequenceUtil.split(this.getApiType(), ',',0,true,true);

    return new TreeSet<>(apiTypeList);
  }

  void hookBeforeSave(){
    this.saveApiClassSet();
    this.saveReqDataTagNameSet();
    this.saveRspDataTagNameSet();
    this.saveApiVisitNum();
    this.saveApiLifeCycleSet();
    this.saveApiTypeSet();
    this.saveContentTypeSet();
    this.saveApiSrcDomainSet();
    this.saveApiDestDomainSet();
    this.saveIsDepartFrontierSet();
    this.saveIsDepartSecurityDomainSet();
    this.saveDataTagDataHLLMapping();
    this.saveApiRiskFragilityCount();
  }

  private void saveApiRiskFragilityCount(){
    this.setApiRiskFragilityCount(this.apiRiskFragilityCounter.get());
  }

  private void saveApiSrcDomainSet(){
    String apiSrcDomainAll = CollUtil.join(this.apiSrcDomainSet, ",");
    this.setApiSrcDomain(apiSrcDomainAll);
  }

  private void saveApiDestDomainSet(){
    String apiDestDomainAll = CollUtil.join(this.apiDestDomainSet, ",");
    this.setApiDestDomain(apiDestDomainAll);
  }

  private void saveApiClassSet(){
    if(this.apiClassSet.contains(ApiClassEnum.API)){
      this.setApiClass(ApiClassEnum.API);
    }else if(this.apiClassSet.contains(ApiClassEnum.URL)) {
      this.setApiClass(ApiClassEnum.URL);
    }else {
      this.setApiClass(ApiClassEnum.API);
    }
  }

  private void saveReqDataTagNameSet(){
    String dataTagName = CharSequenceUtil.join(",", this.reqDataTagNameSet);
    this.setReqDataTagName(dataTagName);
  }

  private void saveRspDataTagNameSet(){
    String dataTagName = CharSequenceUtil.join(",", this.rspDataTagNameSet);
    this.setRspDataTagName(dataTagName);
  }

  private void saveApiVisitNum(){
    this.setApiVisitNum(this.apiVisitCounter.get());
  }

  private void saveApiLifeCycleSet(){
    if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.ACTIVE)) {
      this.setApiLifeCycle(ResLifeCycleEnum.ACTIVE);
    } else if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.RELIVE)) {
      this.setApiLifeCycle(ResLifeCycleEnum.RELIVE);
    } else if (this.apiLifeCycleSet.contains(ResLifeCycleEnum.OFFLINE)) {
      this.setApiLifeCycle(ResLifeCycleEnum.OFFLINE);
    } else {
      this.setApiLifeCycle(ResLifeCycleEnum.NEW);
    }
  }

  private void saveApiTypeSet(){
    String apiTypeAll = CollUtil.join(CollectionUtil.removeBlank(this.apiTypeSet), ",");
    this.setApiType(apiTypeAll);
  }

  private void saveContentTypeSet(){
    String contentTypeAll = CollUtil.join(this.contentTypeSet, ",");
    this.setApiContentType(contentTypeAll);
  }

  private void saveIsDepartFrontierSet(){
    if(this.isDepartFrontierSet.contains(0)){
      this.setIsDepartFrontier(0);
    }else {
      this.setIsDepartFrontier(1);
    }
  }

  private void saveIsDepartSecurityDomainSet(){
    if(this.isDepartSecurityDomainSet.contains(0)){
      this.setIsDepartFrontier(0);
    }else {
      this.setIsDepartFrontier(1);
    }
  }

  public void saveDataTagDataHLLMapping(){
    JSONObject hitLogObj = new JSONObject(this.dataTagDataHLLMapping.size());
    long apiNoRepeatDataVolume = 0;
    for (Entry<String, HLL> hitLogEntry : this.dataTagDataHLLMapping.entrySet()) {
      String dataTag = hitLogEntry.getKey();
      HLL hll = hitLogEntry.getValue();
      apiNoRepeatDataVolume += hll.cardinality();

      byte[] hllBytes = hll.toBytes();
      hitLogObj.put(dataTag, hllBytes);
    }
    this.setApiNoRepeatDataVolume(apiNoRepeatDataVolume);
    String hitLogDetail = hitLogObj.toJSONString(Feature.WriteByteArrayAsBase64);
    if (this.resApiDataTagHitLog == null) {
      ResApiDataTagHitLog hitLog = new ResApiDataTagHitLog();
      hitLog.setApiId(Long.valueOf(this.getApiId()));
      this.resApiDataTagHitLog = hitLog;
    }

    this.resApiDataTagHitLog.setResApiDataTagHitDetail(hitLogDetail);
  }

  /**
   * 加锁，如果当前对象被别的逻辑占用，则一直等待，直到锁释放
   *
   * @return boolean true - 当前对象可用，false - 当前对象已被其他逻辑标记为不可用
   *
   * @author spike.wang
   * @date 2023/6/25 10:50
   */
  boolean waitLock() {
    this.sinkLock.lock();

    boolean available = this.cacheAvailable.get();
    if (!available) {
      this.sinkLock.unlock();
    }

    return available;
  }

  /**
   * 释放锁
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/7/5 17:47
   */
  void releaseLock(){
    this.sinkLock.unlock();
  }

}
