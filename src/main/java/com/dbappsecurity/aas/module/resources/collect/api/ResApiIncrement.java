package com.dbappsecurity.aas.module.resources.collect.api;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter.Feature;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleClearEvent;
import com.dbappsecurity.aas.module.resources.collect.common.AbsResIncrement;
import com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApiOriginData;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import net.agkn.hll.HLL;

/**
 * API资源实时收集的增量信息
 *
 * @author spike.wang
 * @ClassName ResApiIncrement.java
 * @createTime 2024/1/17 0:51:00
 */
@ToString
@Accessors(chain = true)
public class ResApiIncrement extends AbsResIncrement {

  /**
   * 此缓存对应的API的ID。注意，此ID不一定是最终入库的ID，因为可能在缓存期间发生API合并，从而在缓存入库时入库到另一个API ID中
   */
  @Getter
  @Setter
  private Long apiId;

  /**
   * 此条API对应的应用ID，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugAppId;

  /**
   * 此条API的路径，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugReqUrl;

  /**
   * HTTP方法，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugHttpMethod;

  /**
   * 请求数据标签名称集合
   */
  private final Set<String> reqDataTagNameSet = ConcurrentHashMap.newKeySet();

  /**
   * 响应数据标签名称集合
   */
  private final Set<String> rspDataTagNameSet = ConcurrentHashMap.newKeySet();

  /**
   * 最后活跃时间戳毫秒
   */
  private final AtomicLong activeTimestamp = new AtomicLong(0L);

  /**
   * API访问量计数器
   */
  private final AtomicLong apiVisitCounter = new AtomicLong(0L);

  /**
   * 数据标签与HyperLogLog对应关系，用于计算去重数据量
   */
  private final Map<String, HLL> dataTagDataHLLMapping = new ConcurrentHashMap<>(0);

  /**
   * Content Type列表
   */
  private final Set<String> contentTypeSet = ConcurrentHashMap.newKeySet();

  /**
   * API类型列表
   */
  private final Set<String> apiTypeSet = ConcurrentHashMap.newKeySet();

  /**
   * API类型ID列表，用于入库前判断类型是否应该入库（删除类型之后但kafka数据还没有完全清理）
   */
  private final Set<String> apiTypeIdSet = ConcurrentHashMap.newKeySet();

  /**
   * API部署域列表
   */
  private final Set<String> apiDestDomainSet = ConcurrentHashMap.newKeySet();

  /**
   * API访问域列表
   */
  private final Set<String> apiSrcDomainSet = ConcurrentHashMap.newKeySet();

  /**
   * 标识是否应该转到非扫描资产，为true时表示应该转为非扫描资产，为false则不去修改已有的字段
   */
  private final AtomicBoolean toNotScanningAsset = new AtomicBoolean(false);

  /**
   * API是否入库完成
   */
  @Setter
  @Getter
  private boolean resApiPersisted = false;

  /**
   * 数据标签去重数据是否入库完成
   */
  @Setter
  @Getter
  private boolean dataTagHitPersisted = false;

  public ResApiIncrement(Long apiId) {
    this.apiId = apiId;
  }


  /**
   * 增加请求数据标签名称
   *
   * @param dataTagNames 数据标签名称
   *
   * @author spike.wang
   * @date 2023/5/17 15:28
   */
  public void addReqDataTagNames(Collection<String> dataTagNames) {
    addToSet(dataTagNames, this.reqDataTagNameSet);
  }

  /**
   * 增加返回数据标签名称
   *
   * @param dataTagNames 数据标签名称
   *
   * @author stream.shen
   * @date 2023/6/1 11:00
   */
  public void addRspDataTagNames(Collection<String> dataTagNames) {
    addToSet(dataTagNames, this.rspDataTagNameSet);
  }

  /**
   * 刷新活跃时间。取此API的活跃时间与入参的活跃时间的最大值
   *
   * @param eventTime 审计日志的时间
   *
   * @author spike.wang
   * @date 2023/5/17 15:28
   */
  public void refreshActiveTime(Long eventTime) {
    if (eventTime != null) {
      long eventTimeMs = TimeUnit.MICROSECONDS.toMillis(eventTime);
      this.activeTimestamp.accumulateAndGet(eventTimeMs, Math::max);
    }
  }

  /**
   * 增加API访问量
   *
   * @author spike.wang
   * @date 2023/5/17 15:29
   */
  public void increaseApiVisitNum() {
    this.apiVisitCounter.incrementAndGet();
  }

  /**
   * 增加API访问量
   *
   * @param num	 增加的数量
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/8 18:17
  */
  public void increaseApiVisitNum(Long num){
    if(num !=null){
      this.apiVisitCounter.accumulateAndGet(num, Long::sum);
    }
  }

  /**
   * 设置API访问量
   *
   * @param visitNum 访问量
   *
   * @author spike.wang
   * @date 2024/4/25 22:19
   */
  public void setApiVisitNum(long visitNum) {
    this.apiVisitCounter.set(visitNum);
  }

  /**
   * 增加去重数据
   *
   * @param dataTagHitDetailMap 外界的去重数据列表
   *
   * @author spike.wang
   * @date 2023/5/17 15:30
   */
  public void addDataTagData(Map<String, List<String>> dataTagHitDetailMap) {
    if (CollUtil.isEmpty(dataTagHitDetailMap)) {
      return;
    }
    for (Entry<String, List<String>> dataTagEntry : dataTagHitDetailMap.entrySet()) {
      String dataTagName = dataTagEntry.getKey();
      List<String> hitValues = dataTagEntry.getValue();
      this.dataTagDataHLLMapping.compute(dataTagName, (k, v) -> {
        if (v == null) {
          v = new HLL(16, 5);
        }
        for (String hitValue : hitValues) {
          long hashedValue = Hashing.murmur3_128()
              .hashString(hitValue, StandardCharsets.UTF_8)
              .asLong();
          v.addRaw(hashedValue);
        }

        return v;
      });
    }
  }

  /**
   * 增加content-type
   *
   * @param subContentTypes 增加的content-type列表
   *
   * @author spike.wang
   * @date 2024/3/12 11:35
   */
  public void addContentTypes(Set<String> subContentTypes) {
    addToSet(subContentTypes, this.contentTypeSet);
  }

  /**
   * 增加API类型
   *
   * @param apiTypes API类型列表
   *
   * @author spike.wang
   * @date 2024/3/12 11:35
   */
  public void addApiTypes(Collection<String> apiTypes) {
    addToSet(apiTypes, this.apiTypeSet);
  }

  /**
   * 增加API类型ID
   *
   * @param apiTypeIds 增加的API类型ID列表
   *
   * @author spike.wang
   * @date 2024/3/12 11:36
   */
  public void addApiTypeIds(Collection<String> apiTypeIds) {
    addToSet(apiTypeIds, this.apiTypeIdSet);
  }

  /**
   * 增加API部署域
   *
   * @param apiDestDomain 要增加的API部署域
   *
   * @author spike.wang
   * @date 2024/3/12 11:38
   */
  public void addApiDestDomain(Set<String> apiDestDomain) {
    addToSet(apiDestDomain, this.apiDestDomainSet);
  }

  /**
   * 增加API访问域
   *
   * @param apiSrcDomain 要增加的API访问域
   *
   * @author spike.wang
   * @date 2024/3/12 11:39
   */
  public void addApiSrcDomain(Set<String> apiSrcDomain) {
    addToSet(apiSrcDomain, this.apiSrcDomainSet);
  }

  /**
   * 设置此API应该转到非扫描资产
   *
   * @author spike.wang
   * @date 2024/3/12 11:49
   */
  public void setNotScanningAsset() {
    this.toNotScanningAsset.set(true);
  }

  /**
   * 与现有的API资源数据合并，为入库做准备
   *
   * @param existingResApi        表中已有的API资源，不为空
   * @param resApiLifeCycleConfig API生命周期打标配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApi 合并后生成的API资源实体，用于入库。部分字段为null，null的字段不参与更新
   *
   * @author spike.wang
   * @date 2024/3/12 11:51
   */
  public ResApi mergeUpdateResApi(ResApi existingResApi, ResApiLifeCycleConfig resApiLifeCycleConfig) {
    ResApi updateResApi = new ResApi();
    updateResApi.setApiId(existingResApi.getApiId())
        //要靠updateTime作为条件去更新数据库，从而判断是否在数据合并的期间被别人更新了数据
        .setUpdateTime(existingResApi.getUpdateTime());

    updateResApi.setReqDataTagName(this.mergeReqDataTagName(existingResApi));

    updateResApi.setRspDataTagName(this.mergeRspDataTagName(existingResApi));

    updateResApi.setLastActiveTime(this.mergeActiveTime(existingResApi));

    updateResApi.setApiVisitNum(this.mergeVisitNum(existingResApi));

    updateResApi.setApiRiskFragilityCount(null);

    updateResApi.setApiContentType(this.mergeContentType(existingResApi));

    updateResApi.setApiType(this.mergeApiType(existingResApi));

    updateResApi.setApiDestDomain(this.mergeDestDomain(existingResApi));

    updateResApi.setApiSrcDomain(this.mergeSrcDomain(existingResApi));

    LocalDateTime lastActiveTime = updateResApi.getLastActiveTime();
    if (lastActiveTime == null) {
      lastActiveTime = existingResApi.getLastActiveTime();
    }

    updateResApi.setApiLifeCycle(this.updateResLifeCycle(existingResApi, lastActiveTime, resApiLifeCycleConfig));

    updateResApi.setLastReliveTime(
        this.updateLastReliveTime(existingResApi, updateResApi.getApiLifeCycle(), lastActiveTime));

    if (this.toNotScanningAsset.get()) {
      updateResApi.setIsScanningAssets(0);
    }

    return updateResApi;
  }

  /**
   * 合并新老数据的请求数据标签名
   *
   * @param fromResApi 数据库中的API资源
   *
   * @return java.lang.String 合并后的数据标签
   *
   * @author spike.wang
   * @date 2024/3/12 14:06
   */
  private String mergeReqDataTagName(ResApi fromResApi) {
    String existingReqDataTagName = fromResApi.getReqDataTagName();

    return mergeJoinedSet(this.reqDataTagNameSet, existingReqDataTagName);
  }

  /**
   * 合并新老数据的响应标签名
   *
   * @param fromResApi 被合并的API
   *
   * @return java.lang.String 合并后的响应标签，逗号隔开的列表
   *
   * @author spike.wang
   * @date 2024/3/12 14:13
   */
  private String mergeRspDataTagName(ResApi fromResApi) {
    String existingRspDataTagName = fromResApi.getRspDataTagName();

    return mergeJoinedSet(this.rspDataTagNameSet, existingRspDataTagName);
  }

  /**
   * 合并新老数据的活跃时间，取此条API的活跃时间和库中的活跃时间的最大值
   *
   * @param fromResApi 被合并的API
   *
   * @return java.time.LocalDateTime 活跃时间的最大值
   *
   * @author spike.wang
   * @date 2024/3/12 14:15
   */
  private LocalDateTime mergeActiveTime(ResApi fromResApi) {
    return getNewestTime(this.activeTimestamp.get(), fromResApi.getLastActiveTime());
  }

  /**
   * 合并新老数据的访问次数
   *
   * @param fromResApi 被合并的API
   *
   * @return java.lang.Long 新老数据访问次数之和
   *
   * @author spike.wang
   * @date 2024/3/12 14:16
   */
  private Long mergeVisitNum(ResApi fromResApi) {
    long increaseCount = this.apiVisitCounter.get();
    if (increaseCount <= 0L) {
      // 正常逻辑中不可能
      return null;
    }

    Long existingApiVisitNum = fromResApi.getApiVisitNum();
    if (existingApiVisitNum == null) {
      // 正常逻辑中不可能
      return increaseCount;
    }

    return existingApiVisitNum + increaseCount;
  }

  /**
   * 合并新老数据的content-type
   *
   * @param fromResApi 被合并的API
   *
   * @return java.lang.String 合并去重后的content-type，多个用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:17
   */
  private String mergeContentType(ResApi fromResApi) {
    String existingContentType = fromResApi.getApiContentType();

    return mergeJoinedSet(this.contentTypeSet, existingContentType);
  }

  /**
   * 合并新老数据的API类型
   *
   * @param fromResApi 被合并的API
   *
   * @return java.lang.String 合并去重后的API类型
   *
   * @author spike.wang
   * @date 2024/3/12 14:18
   */
  private String mergeApiType(ResApi fromResApi) {
    //推送事件，异步清除API类型打标数据
    EventPublisher.publishEventAsync(new ApiTypeMarkRuleClearEvent(this.apiId,this.apiTypeIdSet));
    //合并API类型打标数据
    List<String> existingApiTypeList = CharSequenceUtil.split(fromResApi.getApiType(), StringPool.COMMA,0,true,true);
    Set<String> existingApiTypeSet = new HashSet<>(this.apiTypeSet);
    existingApiTypeSet.addAll(existingApiTypeList);
    return CollectionUtil.join(existingApiTypeSet,StringPool.COMMA);
  }

  /**
   * 合并新老数据的部署域
   *
   * @param fromResApi 被合并的API资源
   *
   * @return java.lang.String 合并后的部署域，去重后多条数据逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:34
   */
  private String mergeDestDomain(ResApi fromResApi) {
    String existingDestDomain = fromResApi.getApiDestDomain();

    return mergeJoinedSet(this.apiDestDomainSet, existingDestDomain);
  }

  /**
   * 合并新老数据的访问域
   *
   * @param fromResApi 被合并的API资源
   *
   * @return java.lang.String 合并后的访问域，去重后的多条数据用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:36
   */
  private String mergeSrcDomain(ResApi fromResApi) {
    String existingSrcDomain = fromResApi.getApiSrcDomain();

    return mergeJoinedSet(this.apiSrcDomainSet, existingSrcDomain);
  }

  /**
   * 更新API的生命周期
   *
   * @param fromResApi         库中的API资源
   * @param lastActiveTime     缓存与库中合并之后的最后更新时间
   * @param apiLifeCycleConfig API生命周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum 计算出的生命周期，如果没有变化则为null
   *
   * @author spike.wang
   * @date 2024/3/12 14:46
   */
  private ResLifeCycleEnum updateResLifeCycle(ResApi fromResApi, LocalDateTime lastActiveTime,
      ResApiLifeCycleConfig apiLifeCycleConfig) {
    Integer apiLifeCycleMarkPeriod = apiLifeCycleConfig.getApiLifeCycleMarkPeriod();
    //旧的生命周期状态
    ResLifeCycleEnum oldLifeCycle = fromResApi.getApiLifeCycle();
    // 新的生命周期状态
    ResLifeCycleEnum lifeCycle = ResLifeCycleEnum.getLifeCycle(
        fromResApi.getDiscoverTime(),
        lastActiveTime,
        fromResApi.getLastReliveTime(),
        oldLifeCycle,
        apiLifeCycleMarkPeriod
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
   * @param fromResApi     被处理的库中的API资源
   * @param newLifeCycle   计算出的新的生命周期枚举
   * @param lastActiveTime 最后活跃时间
   *
   * @return java.time.LocalDateTime 计算出的最后复活时间，如果不需要修改，则为null
   *
   * @author spike.wang
   * @date 2024/3/12 14:48
   */
  private LocalDateTime updateLastReliveTime(ResApi fromResApi, ResLifeCycleEnum newLifeCycle,
      LocalDateTime lastActiveTime) {
    // 如果当前生命周期为疑似下线，并且入库后的生命周期变成了复活，记录复活时间
    if (ResLifeCycleEnum.OFFLINE == fromResApi.getApiLifeCycle() && ResLifeCycleEnum.RELIVE == newLifeCycle) {
      return lastActiveTime;
    } else {
      return null;
    }
  }

  /**
   * 合并数据标签命中详情，更新去重数据量
   *
   * @param hitLog   库中的去重数据记录
   * @param toResApi 结果更新到的API资源
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog 更新后的去重数据记录实体，将入库
   *
   * @author spike.wang
   * @date 2024/3/12 14:50
   */
  public ResApiDataTagHitLog mergeDataTagHitDetail(ResApiDataTagHitLog hitLog, ResApi toResApi) {
    if (this.dataTagDataHLLMapping.isEmpty()) {
      return null;
    }

    Map<String, HLL> existingHLL = hitLog.generateTagNameHLLMapping();
    Map<String, HLL> allDataDLLMapping = new HashMap<>(existingHLL);

    for (Entry<String, HLL> incrementDataTagEntry : this.dataTagDataHLLMapping.entrySet()) {
      String dataTagName = incrementDataTagEntry.getKey();
      HLL dataTagDetailDLL = incrementDataTagEntry.getValue();
      allDataDLLMapping.compute(dataTagName, (k, v) -> {
        if (v == null) {
          return dataTagDetailDLL;
        }

        v.union(dataTagDetailDLL);

        return v;
      });
    }

    JSONObject hitLogObj = new JSONObject(allDataDLLMapping.size());
    long apiDistinctDataNum = 0;
    for (Entry<String, HLL> hitLogEntry : allDataDLLMapping.entrySet()) {
      String dataTag = hitLogEntry.getKey();
      HLL hll = hitLogEntry.getValue();
      apiDistinctDataNum += hll.cardinality();

      byte[] hllBytes = hll.toBytes();
      hitLogObj.put(dataTag, hllBytes);
    }

    toResApi.setApiNoRepeatDataVolume(apiDistinctDataNum);
    String hitLogDetail = hitLogObj.toJSONString(Feature.WriteByteArrayAsBase64);
    hitLog.setResApiDataTagHitDetail(hitLogDetail);

    return hitLog;
  }

  /**
   * 把当前API增量缓存转为URL增量缓存
   *
   * @param urlId 转换后的URL ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement 转换出来的URL增量缓存
   *
   * @author spike.wang
   * @date 2024/3/12 15:47
   */
  public ResUrlIncrement toResUrlIncrement(Long urlId) {
    ResUrlIncrement resUrlIncrement = new ResUrlIncrement(urlId);

    resUrlIncrement.addUrlTypes(this.apiTypeSet);

    resUrlIncrement.addUrlTypeIds(this.apiTypeIdSet);

    resUrlIncrement.addContentTypes(this.contentTypeSet);

    resUrlIncrement.addSrcDomain(this.apiSrcDomainSet);

    resUrlIncrement.addDestDomain(this.apiDestDomainSet);

    resUrlIncrement.addReqDataTagNames(this.reqDataTagNameSet);

    resUrlIncrement.addRspDataTagNames(this.rspDataTagNameSet);

    resUrlIncrement.refreshActiveTime(this.activeTimestamp.get());

    resUrlIncrement.setUrlVisitNum(this.apiVisitCounter.get());

    if (this.toNotScanningAsset.get()) {
      resUrlIncrement.setNotScanningAsset();
    }

    return resUrlIncrement;
  }

}
