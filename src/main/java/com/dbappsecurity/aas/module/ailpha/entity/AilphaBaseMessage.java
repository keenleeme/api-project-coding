package com.dbappsecurity.aas.module.ailpha.entity;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.ailpha.AilphaMessageUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @Classname :  AlarmLogMessage
 * @Description : 对接ailpha告警日志消息
 * @Date :2023/7/11 9:10
 * @Created by   : lion.li
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AilphaBaseMessage {
  /**
   * 事件ID
   * 对应 : alarmId
   */
  String eventId;
  /**
   * 机器码
   */
  String machineCode;
  /**
   * 流量接口
   * 对应 : ethx
   */
  String interfaceName;
  /**
   * 流量VLAN
   * 对应 vlanId
   */
  String vlanId;
  /**
   * 原始数据类型
   */
  String logType;
  /**
   * 数据类型
   */
  String dataType;
  /**
   * 数据子类
   */
  String dataSubType;
  /**
   * 节点IP地址
   */
  String sendHostAddress;
  /**
   * 设备IP地址
   */
  String deviceAddress;
  /**
   * 设备资产名称
   */
  String deviceName = "安恒API风险监测系统";
  /**
   * 厂商名称
   */
  String productVendorName = "安恒";
  /**
   * 产品名称
   */
  String deviceSendProductName = "安恒API风险监测系统";
  /**
   * 产品类型
   */
  String deviceProductType = "API风险监测系统";
  /**
   * 产品版本
   */
  String deviceVersion = "V1.0";
  /**
   * 采集器接收时间
   */
  String collectorReceiptTime;
  /**
   * 设备接收时间
   */
  String deviceReceiptTime;
  /**
   * 起始时间
   * 对应 eventTime
   */
  String startTime;
  /**
   * 结束时间
   */
  String endTime;
  /**
   * 流ID
   * 对应 sessionId
   */
  String logSessionId;
  /**
   * 传输协议
   * 对应 protoTrans
   */
  String transProtocol;
  /**
   * 应用协议
   * 对应 protoApp
   */
  String appProtocol;
  /**
   * 事件名称
   * alarmName
   */
  String name;
  /**
   * 事件消息
   * ${alert.signature}。来源：${srcAddress}/${srcPort}，目的：${destAddress}/${destPort}
   */
  String message;
  /**
   * 事件级别 事件严重程度，事件对网络安全可能造成的破坏性的相对度量值
   * 无风险日志/原始日志 ： 0
   * 低危:3
   * 中危:5
   * 高危:7
   * 对应 alarmLevel
   */
  int severity;
  /**
   * 来源地址
   * sip
   */
  String srcAddress;
  /**
   * NAT后来源地址
   */
  String srcTransAddress;
  /**
   * 来源端口
   * sport
   */
  Integer srcPort;
  /**
   * 来源MAC地址
   * smac
   */
  String srcMacAddress;
  /**
   * 目的地址
   * dip
   */
  String destAddress;
  /**
   * 目的端口
   * dport
   */
  Integer destPort;
  /**
   * 目的MAC地址
   * dmac
   */
  String destMacAddress;

  /**
   * 规则分类
   */
  String ruleType;
  /**
   * HTTP请求ContentType
   */
  String requestContentType;
  /**
   * HTTP响应ContentType
   * contentType
   */
  String responseContentType;
  /**
   * 来源国家
   */
  String srcGeoCountry;
  /**
   * 来源地区
   */
  String srcGeoRegion;
  /**
   * 来源城市
   */
  String srcGeoCity;
  /**
   * 来源详细地址
   */
  String srcGeoAddress;
  /**
   * 来源纬度
   */
  String srcGeoLatitude;
  /**
   * 来源经度
   */
  String srcGeoLongitude;
  /**
   * 目的国家
   */
  String destGeoCountry;
  /**
   * 目的地区
   */
  String destGeoRegion;
  /**
   * 目的城市
   */
  String destGeoCity;
  /**
   * 目的详细地址
   */
  String destGeoAddress;
  /**
   * 目的纬度
   */
  String destGeoLatitude;
  /**
   * 目的经度
   */
  String destGeoLongitude;
  /**
   * 数据流方向
   */
  String direction;
  /**
   * 事件结果分类 OK、FAIL、Attempt
   * rspSuccess
   */
  String catOutcome;
  /**
   * 协议通信ID
   */
  String txId;
  /**
   * 发送到客户端字节数
   * rspLen
   */
  Long bytesOut;
  /**
   * 发送到服务端字节数
   * reqLen
   */
  Long bytesIn;
  /**
   * 发送到客户端数据包数
   */
  String pktsIn;
  /**
   * 发送到服务端数据包数
   */
  String pktsOut;
  /**
   * 受影响系统
   */
  String affectProduct;
  /**
   * 受攻击目标
   */
  String attackTarget;

  /**
   * CVE编号
   */
  String cve;

  /**
   * 标签
   * dataTagLevel
   */
  String tag;
  /**
   * ATT&CK攻击战术ID
   */
  String tacticId;
  /**
   * ATT&CK攻击技术ID
   */
  String techniquesId;
  /**
   * ATT&CK攻击子技术ID
   */
  String subTechniquesId;
  /**
   * ATT&CK攻击技术名称
   */
  String techniquesName;
  /**
   * 情报分类
   */
  String IoCType;
  /**
   * 情报IoC
   */
  String IoC;
  /**
   * 情报Hash
   */
  String IoCHash;
  /**
   * 情报危害等级
   */
  String IoCLevel;
  /**
   * 情报攻击者意图
   */
  String IoCAttackerPortrait;
  /**
   * 情报是否属于APT组织
   */
  String isAPT;
  /**
   * 情报类型
   */
  String mclass;
  /**
   * 情报子类
   */
  String sclass;
  /**
   * 恶意家族ID
   */
  String familyId;
  /**
   * 恶意组织团伙ID
   */
  String organizationId;
  /**
   * 匹配情报库
   */
  String TIName;
  /**
   * 情报置信度
   */
  String confidence;

  /**
   * 登录方式
   */
  String loginType;
  /**
   * HTTP请求域名
   * reqDomain
   */
  String destHostName;
  /**
   * HTTP请求方法
   * httpMethod
   */
  String requestMethod;
  /**
   * HTTP协议版本;
   */
  String httpVersion;
  /**
   * HTTP请求URI 带参数
   * reqUrl
   */
  String requestUrlQuery;
  /**
   * HTTP请求URL 不带参数
   */
  String requestUrl;
  /**
   * HTTPRefer
   */
  String httpReferer;
  /**
   * HTTPUserAgent
   * userAgent
   */
  String accessAgent;
  /**
   * HTTP响应码
   * rspCode
   */
  String responseCode;
  /**
   * HTTP请求头
   * reqLine+reqHeaderAll
   */
  String requestHeader;
  /**
   * HTTP请求Body
   * reqBody
   */
  String requestBody;
  /**
   * HTTP响应头
   * rspLine+rspHeaderAll
   */
  String responseHeader;
  /**
   * HTTP响应Body
   * rspBody
   */
  String responseMsg;
  /**
   * TODO 响应时间(单位不一致)
   * rspTime
   */
  Long responseTime;
  /**
   * XFF头
   */
  String XFF;
  /**
   * 来源用户名
   * loginUser
   */
  String srcUserName;
  /**
   * 密码
   */
  String passwd;
  /**
   * 取证PCAP
   */
  String pcapRecord;
  /**
   * 事件数量
   */
  int eventCount;

  /**
   * 设备资产类型
   */
  String deviceAssetSubType = "API风险监测系统";

  /**
   * 设备资产类型主键
   */
  String deviceAssetSubTypeId = "61";

  /**
   * 将 event对象里的字段赋值给 AlarmLogMessage
   * @param event event
   */
  public void buildCommon(AbstractLogEvent event,AilphaBaseMessage msg){

    msg.setInterfaceName(event.getEthx());
    msg.setVlanId(event.getVlanId());
    msg.setLogSessionId(event.getSessionId());
    msg.setTransProtocol(event.getProtoTrans());
    msg.setAppProtocol(event.getProtoApp());
    msg.setSrcAddress(event.getSip());
    msg.setSrcPort(event.getSport());
    msg.setSrcMacAddress(event.getSmac());
    msg.setDestAddress(event.getDip());
    msg.setDestPort(event.getDport());
    msg.setDestMacAddress(event.getDmac());
    msg.setResponseContentType(event.getContentType());
    msg.setBytesOut(event.getRspLen());
    msg.setBytesIn(event.getReqLen());
    msg.setDestHostName(event.getReqDomain());
    msg.setRequestMethod(event.getHttpMethod());
    msg.setRequestUrlQuery(event.getReqUrl());
    msg.setAccessAgent(event.getUserAgent());
    msg.setResponseCode(event.getRspCode());

    msg.setSrcUserName(event.getLoginUser());

    //事件时间 设备接收时间
    String eventTime = DateUtil.format(new Date(TimeUnit.MICROSECONDS.toMillis(event.getEventTime())), "yyyy-MM-dd HH:mm:ss");
    msg.setCollectorReceiptTime(eventTime);
    msg.setDeviceReceiptTime(eventTime);
    msg.setStartTime(eventTime);
    msg.setEndTime(eventTime);

    //HTTP请求ContentType
    msg.setRequestContentType(AilphaMessageUtil.buildRequestContentType(event.getReqHeaderAll()));
    //处理来源地区
    JSONObject srcAddr = AilphaMessageUtil.buildAddr(event.getSipRegionName(), event.getIsSipAbroad());
    msg.setSrcGeoCountry(srcAddr.getString("country"));
    msg.setSrcGeoRegion(srcAddr.getString("region"));
    msg.setSrcGeoCity(srcAddr.getString("city"));
    //处理目的地区
    JSONObject destAddr = AilphaMessageUtil.buildAddr(event.getDipRegionName(), event.getIsDipAbroad());
    msg.setDestGeoCountry(destAddr.getString("country"));
    msg.setDestGeoRegion(destAddr.getString("region"));
    msg.setDestGeoCity(destAddr.getString("city"));
    //数据标签
    msg.setTag(AilphaMessageUtil.buildTag(event.getDataTagLevel()));
    //事件结果
    msg.setCatOutcome(AilphaMessageUtil.buildCatOutcome(event.getRspSuccess()));
    //协议版本
    msg.setHttpVersion(AilphaMessageUtil.buildHttpVersion(event.getRspLine()));
    //requestUrl 不带参数url
    msg.setRequestUrl(AilphaMessageUtil.buildUrl(event.getReqUrl()));
    //httpReferer 协议+域名
    msg.setHttpReferer(AilphaMessageUtil.buildHttpReferer(event.getProtoApp(),event.getReqDomain()));
    //请求头
    msg.setRequestHeader(AilphaMessageUtil.buildHeader(event.getReqLine(),event.getReqHeaderAll()));
    //响应头
    msg.setResponseHeader(AilphaMessageUtil.buildHeader(event.getRspLine(),event.getRspHeaderAll()));
    //请求体
    msg.setRequestBody(AilphaMessageUtil.truncateString(event.getReqBody()));
    //响应体
    msg.setResponseMsg(AilphaMessageUtil.truncateString(event.getRspBody()));
    //响应时间(后端此字段无效)
    msg.setResponseTime(AilphaMessageUtil.buildResponseTime(event.getRspTime()));
    //XFF
    msg.setXFF(event.getXff());
    //数据流方向
    msg.setDirection(AilphaMessageUtil.buildDirection(event.getSipRegionName(),event.getDipRegionName()));
  }

}
