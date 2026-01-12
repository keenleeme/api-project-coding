package com.dbappsecurity.aas.module.resources.collect.url;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.module.api.type.mark.entity.UrlTypeMarkRuleClearEvent;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement;
import com.dbappsecurity.aas.module.resources.collect.common.AbsResIncrement;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * URL资源增量信息
 *
 * @author spike.wang
 * @ClassName ResUrlIncrement.java
 * @createTime 2024/2/20 10:22:00
 */
@Slf4j
public class ResUrlIncrement extends AbsResIncrement {


  /**
   * URL资源ID
   */
  @Getter
  @Setter
  private Long urlId;

  /**
   * 应用ID，为入库时debug使用
   */
  @Getter
  @Setter
  private String debugAppId;

  /**
   * 访问路径，为入库时debug使用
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
   * URL返回的content-type集合
   */
  private final Set<String> contentTypeSet = ConcurrentHashMap.newKeySet();

  /**
   * 部署域集合
   */
  private final Set<String> destDomainSet = ConcurrentHashMap.newKeySet();
  /**
   * 访问域集合
   */
  private final Set<String> srcDomainSet = ConcurrentHashMap.newKeySet();
  /**
   * 访问量计数
   */
  private final AtomicLong visitCounter = new AtomicLong(0L);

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
   * URL类型集合
   */
  private final Set<String> urlTypeSet = ConcurrentHashMap.newKeySet();
  /**
   * URL类型主键集合
   */
  private final Set<String> urlTypeIdSet = ConcurrentHashMap.newKeySet();

  /**
   * 客户端IP集合
   */
  private final Set<String> sipSet = ConcurrentHashMap.newKeySet();
  /**
   * 响应码集合
   */
  private final Set<String> rspCodeSet = ConcurrentHashMap.newKeySet();
  /**
   * 标识是否应该转到非扫描资产，为true时表示应该转为非扫描资产，为false则不去修改已有的字段
   */
  private final AtomicBoolean toNotScanningAsset = new AtomicBoolean(false);


  public ResUrlIncrement(Long urlId) {
    this.urlId = urlId;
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
   * @author stream.shen
   */
  public void addRspDataTagNames(Collection<String> dataTagNames) {
    addToSet(dataTagNames, this.rspDataTagNameSet);
  }

  /**
   * 刷新活跃时间。取此URL的活跃时间与入参的活跃时间的最大值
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
   * 增加URL访问量
   *
   * @author spike.wang
   */
  public void increaseUrlVisitNum() {
    this.visitCounter.incrementAndGet();
  }

  /**
   * 增加URL访问量
   *
   * @author spike.wang
   */
  public void increaseUrlVisitNum(Long num) {
    if(num != null){
      this.visitCounter.accumulateAndGet(num, Long::sum);
    }
  }

  /**
   * 设置URL访问量
   *
   * @param visitNum 访问量
   *
   * @author spike.wang
   * @date 2024/4/25 22:19
   */
  public void setUrlVisitNum(long visitNum) {
    this.visitCounter.set(visitNum);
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
   * 增加类型
   *
   * @param types 类型列表
   *
   * @author spike.wang
   * @date 2024/3/12 11:35
   */
  public void addUrlTypes(Collection<String> types) {
    addToSet(types, this.urlTypeSet);
  }

  /**
   * 增加类型主键
   *
   * @param typeIds 类型主键列表
   *
   * @author stream.shen
   * @date 2024/3/27 17:27
   */
  public void addUrlTypeIds(Collection<String> typeIds) {
    addToSet(typeIds, this.urlTypeIdSet);
  }

  /**
   * 增加部署域
   *
   * @param destDomain 要增加的部署域
   *
   * @author spike.wang
   * @date 2024/3/12 11:38
   */
  public void addDestDomain(Collection<String> destDomain) {
    addToSet(destDomain, this.destDomainSet);
  }

  /**
   * 增加访问域
   *
   * @param srcDomain 要增加的访问域
   *
   * @author spike.wang
   * @date 2024/3/12 11:39
   */
  public void addSrcDomain(Collection<String> srcDomain) {
    addToSet(srcDomain, this.srcDomainSet);
  }

  /**
   * 增加客户端IP
   *
   * @param sip 要增加的客户端IP
   *
   * @author spike.wang
   * @date 2024/3/12 11:36
   */
  public void addSip(String sip) {
    addToSet(sip, this.sipSet);
  }

  /**
   * 增加客户端IP
   *
   * @param sips	要增加的客户端IP集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/8 18:06
   */
  public void addSip(Collection<String> sips){
    addToSet(sips,this.sipSet);
  }

  /**
   * 增加响应码
   *
   * @param rspCode 增加的响应码
   *
   * @author spike.wang
   * @date 2024/3/12 11:36
   */
  public void addRspCode(String rspCode) {
    addToSet(rspCode, this.rspCodeSet);
  }

  /**
   * 增加响应码
   *
   * @param rspCodes	增加的响应码集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 12:32
   */
  public void addRspCodes(Collection<String> rspCodes){
    addToSet(rspCodes,this.rspCodeSet);
  }


  /**
   * 设置此URL应该转到非扫描资产
   *
   * @author spike.wang
   * @date 2024/3/12 11:49
   */
  public void setNotScanningAsset() {
    this.toNotScanningAsset.set(true);
  }

  /**
   * 与现有的URL资源合并，为入库做准备
   *
   * @param existingResUrl 表中已有的URL资源，不为空
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResUrl 合并后生成的URL资源，非空字段用于入库
   *
   * @author spike.wang
   * @date 2024/3/13 0:38
   */
  public ResUrl mergeUpdateResUrl(ResUrl existingResUrl) {
    ResUrl resUrl = new ResUrl();
    resUrl.setUrlId(existingResUrl.getUrlId())
        .setUpdateTime(existingResUrl.getUpdateTime());

    resUrl.setReqDataTagName(this.mergeReqDataTagName(existingResUrl));

    resUrl.setRspDataTagName(this.mergeRspDataTagName(existingResUrl));

    resUrl.setLastActiveTime(this.mergeActiveTime(existingResUrl));

    resUrl.setUrlVisitNum(this.mergeVisitNum(existingResUrl));

    resUrl.setUrlContentType(this.mergeContentType(existingResUrl));

    resUrl.setUrlType(this.mergeUrlType(existingResUrl));

    resUrl.setUrlDestDomain(this.mergeDestDomain(existingResUrl));

    resUrl.setUrlSrcDomain(this.mergeSrcDomain(existingResUrl));

    resUrl.setSip(this.mergeSip(existingResUrl));

    resUrl.setRspCode(this.mergeRspCode(existingResUrl));

    return resUrl;
  }

  /**
   * 合并新老数据的请求数据标签名
   *
   * @param fromResUrl 数据库中的URL资源
   *
   * @return java.lang.String 合并后的数据标签
   *
   * @author spike.wang
   * @date 2024/3/12 14:06
   */
  private String mergeReqDataTagName(ResUrl fromResUrl) {
    String existingReqDataTagName = fromResUrl.getReqDataTagName();

    return mergeJoinedSet(this.reqDataTagNameSet, existingReqDataTagName);
  }

  /**
   * 合并新老数据的响应标签名
   *
   * @param fromResUrl 被合并的URL
   *
   * @return java.lang.String 合并后的响应标签，逗号隔开的列表
   *
   * @author spike.wang
   * @date 2024/3/12 14:13
   */
  private String mergeRspDataTagName(ResUrl fromResUrl) {
    String existingRspDataTagName = fromResUrl.getRspDataTagName();

    return mergeJoinedSet(this.rspDataTagNameSet, existingRspDataTagName);
  }

  /**
   * 合并新老数据的活跃时间，取此条URL的活跃时间和库中的活跃时间的最大值
   *
   * @param fromResUrl 被合并的URL
   *
   * @return java.time.LocalDateTime 活跃时间的最大值
   *
   * @author spike.wang
   * @date 2024/3/12 14:15
   */
  private LocalDateTime mergeActiveTime(ResUrl fromResUrl) {
    return getNewestTime(this.activeTimestamp.get(), fromResUrl.getLastActiveTime());
  }

  /**
   * 合并新老数据的访问次数
   *
   * @param fromResUrl 被合并的URL
   *
   * @return java.lang.Long 新老数据访问次数之和
   *
   * @author spike.wang
   * @date 2024/3/12 14:16
   */
  private Long mergeVisitNum(ResUrl fromResUrl) {
    long increaseCount = this.visitCounter.get();
    if (increaseCount <= 0L) {
      // 正常逻辑中不可能
      return null;
    }

    Long existingApiVisitNum = fromResUrl.getUrlVisitNum();
    if (existingApiVisitNum == null) {
      // 正常逻辑中不可能
      return increaseCount;
    }

    return existingApiVisitNum + increaseCount;
  }

  /**
   * 合并新老数据的content-type
   *
   * @param fromResUrl 被合并的URL
   *
   * @return java.lang.String 合并去重后的content-type，多个用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:17
   */
  private String mergeContentType(ResUrl fromResUrl) {
    String existingContentType = fromResUrl.getUrlContentType();

    return mergeJoinedSet(this.contentTypeSet, existingContentType);
  }

  /**
   * 合并新老数据的URL类型
   *
   * @param fromResUrl 被合并的URL
   *
   * @return java.lang.String 合并去重后的URL类型
   *
   * @author spike.wang
   * @date 2024/3/12 14:18
   */
  private String mergeUrlType(ResUrl fromResUrl) {
    if (CollectionUtil.isNotEmpty(this.urlTypeIdSet)) {
      //正常业务逻辑中不会对url进行API类型打标，因此urlTypeIdSet不为空说明这个url一定是api转过来的，需要进一步判断是否需要进行API类型历史数据清除
      EventPublisher.publishEventAsync(new UrlTypeMarkRuleClearEvent(this.urlId, this.urlTypeIdSet));
    }
    return mergeJoinedSet(this.urlTypeSet, fromResUrl.getUrlType());
  }

  /**
   * 合并新老数据的部署域
   *
   * @param fromResUrl 被合并的URL资源
   *
   * @return java.lang.String 合并后的部署域，去重后多条数据逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:34
   */
  private String mergeDestDomain(ResUrl fromResUrl) {
    String existingDestDomain = fromResUrl.getUrlDestDomain();

    return mergeJoinedSet(this.destDomainSet, existingDestDomain);
  }

  /**
   * 合并新老数据的访问域
   *
   * @param fromResUrl 被合并的URL资源
   *
   * @return java.lang.String 合并后的访问域，去重后的多条数据用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/12 14:36
   */
  private String mergeSrcDomain(ResUrl fromResUrl) {
    String existingSrcDomain = fromResUrl.getUrlSrcDomain();

    return mergeJoinedSet(this.srcDomainSet, existingSrcDomain);
  }

  /**
   * 合并新老数据的客户端IP
   *
   * @param fromResUrl 被合并的URL资源
   *
   * @return java.lang.String 合并后的客户端IP，去重后的多条数据用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/13 0:44
   */
  private String mergeSip(ResUrl fromResUrl) {
    String existingSip = fromResUrl.getSip();

    return mergeJoinedSet(this.sipSet, existingSip);
  }

  /**
   * 合并新老数据的响应码
   *
   * @param fromResUrl 被合并的URL资源
   *
   * @return java.lang.String 合并后的响应码，去重后多条数据用逗号隔开
   *
   * @author spike.wang
   * @date 2024/3/13 0:51
   */
  private String mergeRspCode(ResUrl fromResUrl) {
    String existingRspCode = fromResUrl.getRspCode();

    return mergeJoinedSet(this.rspCodeSet, existingRspCode);
  }

  /**
   * 转成API增量缓存
   *
   * @param apiId 对应的API的ID
   *
   * @return com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement 生成的API增量缓存
   *
   * @author spike.wang
   * @date 2024/3/13 0:51
   */
  public ResApiIncrement toResApiIncrement(Long apiId) {
    ResApiIncrement resApiIncrement = new ResApiIncrement(apiId);

    resApiIncrement.addApiSrcDomain(this.srcDomainSet);

    resApiIncrement.addApiDestDomain(this.destDomainSet);

    resApiIncrement.addApiTypes(this.urlTypeSet);

    resApiIncrement.addContentTypes(this.contentTypeSet);

    resApiIncrement.addReqDataTagNames(this.reqDataTagNameSet);

    resApiIncrement.addRspDataTagNames(this.rspDataTagNameSet);

    resApiIncrement.setApiVisitNum(this.visitCounter.get());

    resApiIncrement.refreshActiveTime(this.activeTimestamp.get());

    if (this.toNotScanningAsset.get()) {
      resApiIncrement.setNotScanningAsset();
    }

    return resApiIncrement;
  }

}
