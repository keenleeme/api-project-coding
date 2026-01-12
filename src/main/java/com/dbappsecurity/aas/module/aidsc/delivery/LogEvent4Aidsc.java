package com.dbappsecurity.aas.module.aidsc.delivery;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogTag;
import java.util.List;
import java.util.Objects;

import lombok.Getter;

/**
 * Aidsc日志事件对象公共类
 *
 * @author stream.shen
 * @ClassName AbstractLogEvent4Aidsc.java
 * @createTime 2024/7/4 17:15:00
 */
@Getter
public class LogEvent4Aidsc<T extends AbstractLogEvent> {

  @Getter
  private T logEvent;

  /**
   * 来源国家
   */
  private String srcGeoCountry;

  /**
   * 来源地区
   */
  private String srcGeoRegion;

  /**
   * 来源城市
   */
  private String srcGeoCity;

  /**
   * 目的国家
   */
  private String destGeoCountry;

  /**
   * 目的地区
   */
  private String destGeoRegion;

  /**
   * 目的城市
   */
  private String destGeoCity;

  /**
   * http version
   */
  private String httpVersion;

  /**
   * http referer
   */
  private String httpReferer;

  public LogEvent4Aidsc(T logEvent) {
    Objects.requireNonNull(logEvent);
    this.logEvent = logEvent;
    this.buildSrcRelatedParams(logEvent);
    this.buildDestRelatedParams(logEvent);
    this.buildHttpVersion(logEvent);
    this.buildHttpReferer(logEvent);
  }

  private void buildSrcRelatedParams(T logEvent){
    //处理来源国家(src_geo_country)、来源地区(src_geo_region)、来源城市(src_geo_address) 从 sip_region_name 字段解析
    //从 sipRegionName和 isSipAbroad字段解析，如果 isSipAbroad 为1则srcGeoCountry取sipRegionName，srcGeoRegion为空字符串，
    // srcGeoCity为空字符串；反之，srcGeoCountry为 中国，将sipRegionName字段根据/左右分隔成两个字符串，
    // 先后赋值给srcGeoRegion和srcGeoCity
    this.srcGeoCountry = StringPool.EMPTY;
    this.srcGeoRegion = StringPool.EMPTY;
    this.srcGeoCity = StringPool.EMPTY;
    String sipRegionName = logEvent.getSipRegionName();
    if (CharSequenceUtil.isNotBlank(sipRegionName)) {
      int isSipAbroad = logEvent.getIsSipAbroad();
      if (isSipAbroad == 1) {
        //境外
        this.srcGeoCountry = sipRegionName;
      } else {
        //境内
        this.srcGeoCountry = "中国";
        this.srcGeoRegion = CharSequenceUtil.subBefore(sipRegionName, StringPool.SLASH, false);
        this.srcGeoCity = CharSequenceUtil.subAfter(sipRegionName, StringPool.SLASH, true);
      }
    }
  }

  private void buildDestRelatedParams(T logEvent){
    //处理目的国家(dest_geo_country)、目的地区(dest_geo_region)、目的城市(dest_geo_address) 从 dip_region_name 字段解析
    //从 dipRegionName和 isDipAbroad字段解析，如果 isDipAbroad 为1则destGeoCountry取dipRegionName，destGeoRegion为空字符串，
    // destGeoCity为空字符串；反之，destGeoCountry为 中国，将dipRegionName字段根据/左右分隔成两个字符串，
    // 先后赋值给destGeoRegion和destGeoCity
    this.destGeoCountry = StringPool.EMPTY;
    this.destGeoRegion = StringPool.EMPTY;
    this.destGeoCity = StringPool.EMPTY;
    String dipRegionName = logEvent.getDipRegionName();
    if (CharSequenceUtil.isNotBlank(dipRegionName)) {
      int isDipAbroad = logEvent.getIsDipAbroad();
      if (isDipAbroad == 1) {
        //境外
        this.destGeoCountry = dipRegionName;
      } else {
        //境内
        this.destGeoCountry = "中国";
        this.destGeoRegion = CharSequenceUtil.subBefore(dipRegionName, StringPool.SLASH, false);
        this.destGeoCity = CharSequenceUtil.subAfter(dipRegionName, StringPool.SLASH, true);
      }
    }
  }

  private void buildHttpVersion(T logEvent){
    //处理http版本(http_version)，从req_line字段中提取，POST /testa HTTP/1.1
    this.httpVersion = StringPool.EMPTY;
    String reqLine = logEvent.getReqLine();
    if (CharSequenceUtil.isNotBlank(reqLine)) {
      List<String> splitStr = CharSequenceUtil.split(reqLine, StringPool.SPACE, true, true);
      if (splitStr.size() == 3) {
        this.httpVersion = splitStr.get(2);
      }
    }
  }

  private void buildHttpReferer(T logEvent){
    //处理 http_referer，从 req_header_all 中提取Referer字段内容
    this.httpReferer = MapUtil.getStr(logEvent.getReqHeaderAll(),"Referer","");
  }

  public String lookupTemplateKey(String key){
    return AbstractLogEvent.safeString(this.lookupTemplateCommonKey(key));
  };

  protected Object lookupTemplateCommonKey(String key) {
    return switch (key) {
      case AbstractLogTag.DATA_TAG_LEVEL -> this.getDataTagLevel();
      case AbstractLogTag.REQ_BODY -> this.getReqBody();
      case AbstractLogTag.REQ_HEADER_ALL -> this.getReqHeaderAll();
      case AbstractLogTag.RSP_BODY -> this.getRspBody();
      case AbstractLogTag.RSP_HEADER_ALL -> this.getRspHeaderAll();
      case AbstractLogTag.REQ_LINE -> this.getReqLine();
      case AbstractLogTag.LOGIN_USER -> this.getLoginUser();
      case AbstractLogTag.USER_AGENT -> this.getUserAgent();
      case AbstractLogTag.RSP_LINE -> this.getRspLine();
      case SRC_GEO_COUNTRY -> this.getSrcGeoCountry();
      case SRC_GEO_REGION -> this.getSrcGeoRegion();
      case SRC_GEO_CITY -> this.getSrcGeoCity();
      case DEST_GEO_COUNTRY -> this.getDestGeoCountry();
      case DEST_GEO_REGION -> this.getDestGeoRegion();
      case DEST_GEO_CITY -> this.getDestGeoCity();
      case HTTP_VERSION -> this.getHttpVersion();
      case HTTP_REFERER -> this.getHttpReferer();
      case IS_SENSITIVE -> this.getIsSensitive();
      case AbstractLogTag.APP_ID -> this.logEvent.getAppId();
      case AbstractLogTag.API_ID -> this.logEvent.getApiId();
      default -> this.logEvent.lookupTemplateKey(key);
    };
  }

  private String getDataTagLevel() {
    return this.quote(this.logEvent.getDataTagLevel());
  }

  private String getReqBody() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getReqBody()),
        0,5000);
  }

  private String getReqHeaderAll() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getReqHeaderAll()),
        0,5000);
  }

  private String getRspBody() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getRspBody()),
        0,5000);
  }

  private String getRspHeaderAll() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getRspHeaderAll()),
        0,5000);
  }

  private String getReqLine() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getReqLine()),
        0,5000);
  }

  private String getLoginUser() {
    return this.quote(this.logEvent.getLoginUser());
  }

  private String getUserAgent() {
    return this.quote(this.logEvent.getUserAgent());
  }

  private String getRspLine() {
    return CharSequenceUtil.sub(this.quote(this.logEvent.getRspLine()),
        0,50);
  }

  private Integer getIsSensitive(){
    //dataTagLevel 字段不为空表示敏感，0-不敏感，1-敏感
    return MapUtil.isNotEmpty(this.logEvent.getDataTagLevel())?1:0;
  }

  /**
   * 将对象转换为json字符串
   * 对所有双引号做转义处理（使用双反斜杠做转义）
   * 为了能在HTML中较好的显示，会将</转义为<\/ JSON字符串中不能包含控制字符和未经转义的引号和反斜杠
   *
   * @param object
   * @return java.lang.String
   * @throws
   * @author stream.shen
   * @date 2023/7/25 11:32
   */
  protected String quote(Object object) {
    if (ObjectUtil.isNotNull(object)) {
      return JSONUtil.quote(JSONUtil.toJsonStr(object), false);
    } else {
      return StringPool.EMPTY;
    }
  }

  private static final String SRC_GEO_COUNTRY = "srcGeoCountry";

  private static final String SRC_GEO_REGION = "srcGeoRegion";

  private static final String SRC_GEO_CITY = "srcGeoCity";

  private static final String DEST_GEO_COUNTRY = "destGeoCountry";

  private static final String DEST_GEO_REGION = "destGeoRegion";

  private static final String DEST_GEO_CITY = "destGeoCity";

  private static final String HTTP_VERSION = "httpVersion";

  private static final String HTTP_REFERER = "httpReferer";

  private static final String IS_SENSITIVE = "isSensitive";

}
