package com.dbappsecurity.aas.module.aidsc.delivery;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.json.Object2JsonStrConverter;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据安全管控平台HTTP请求发送配置对象(system_config表)
 *
 * @author stream.shen
 * @ClassName AidscConfig.java
 * @createTime 2022/9/3 16:55:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class AidscDbConfig implements Serializable {

  public static final String CONFIG_GROUP = "aidsc";

  /**
   * 对接数据安全管控平台是否启用 0-不启用 1-启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aidscEnable")
  private Integer aidscEnable;

  /**
   * 数据安全管控平台地址 https://{ip}:{port}/
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aidscEndpoint")
  private String aidscEndpoint;

  /**
   * 数据安全管控平台其他配置
   */
  @JsonSerialize(converter = Object2JsonStrConverter.class, contentConverter = Object2JsonStrConverter.class)
  @SystemConfigField(group = CONFIG_GROUP, key = "aidscExtraConfig")
  private AidscExtraConfig aidscExtraConfig;

  /**
   * 数据安全管控平台Kafka配置(数据预统计)
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aidscKafkaAddress")
  private String aidscKafkaAddress;

  /**
   * Aidsc平台发送数据字段长度限制配置
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aidscFieldLengthLimitConfig")
  private AidscFieldLengthLimitConfig aidscFieldLengthLimitConfig;

  /**
   * kafka主题
   */
  private String aidscKafkaTopic;

  public void setAidscExtraConfig(String aidscExtraConfig) {
    try {
      this.aidscExtraConfig = JSON.parseObject(aidscExtraConfig, AidscExtraConfig.class);
    } catch (Exception e) {
      log.error("Aidsc额外配置参数json格式转换异常，原始数据为：{}", aidscExtraConfig);
      this.aidscExtraConfig = new AidscExtraConfig();
    }
  }

  public String getAidscExtraConfig() {
    if (ObjectUtil.isNotNull(this.aidscExtraConfig)) {
      return JSONObject.toJSONString(this.aidscExtraConfig);
    } else {
      return null;
    }
  }

  public AidscExtraConfig getAidscExtraConfigObj() {
    return this.aidscExtraConfig;
  }

  public void setAidscFieldLengthLimitConfig(String aidscFieldLengthLimitConfig) {
    try {
      this.aidscFieldLengthLimitConfig = JSON.parseObject(aidscFieldLengthLimitConfig, AidscFieldLengthLimitConfig.class);
    } catch (Exception e) {
      log.error("Aidsc平台发送数据字段长度限制配置参数json格式转换异常，原始数据为：{}", aidscFieldLengthLimitConfig);
      this.aidscFieldLengthLimitConfig = new AidscFieldLengthLimitConfig();
    }
  }

  public String getAidscFieldLengthLimitConfig() {
    if (ObjectUtil.isNotNull(this.aidscFieldLengthLimitConfig)) {
      return JSONObject.toJSONString(this.aidscFieldLengthLimitConfig);
    } else {
      return null;
    }
  }

  public AidscFieldLengthLimitConfig getAidscFieldLengthLimitConfigObj() {
    return this.aidscFieldLengthLimitConfig;
  }

  /**
   * 数据安全管控平台其他配置
   */
  @Data
  public static class AidscExtraConfig implements Serializable {

    /**
     * 用户名称
     */
    private String user;
    /**
     * token
     */
    private String token;
  }

  /**
   * Aidsc平台发送数据字段长度限制配置
   */
  @Data
  public static class AidscFieldLengthLimitConfig implements Serializable{

    /**
     * 告警日志转安全事件字段长度限制配置map
     */
    private Map<String,Integer> alarmDelivery;

    public Integer getFieldLimitLength(String k1){
      Integer length = null;
          if(CollectionUtil.isNotEmpty(alarmDelivery)){
            length = alarmDelivery.get(k1);
          }
      return length;
    }

  }

}
