package com.dbappsecurity.aas.module.system.ipgeo.entity;

import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * IP地理库展示类
 *
 * @author zhen.li
 * @ClassName IPGeolocationVO.java
 * @createTime 2025/9/23 14:50:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class IPGeolocationVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -5385369763763813167L;

  /**
   * IP地址
   */
  private String ipAddress;

  /**
   * 国家
   */
  private String country;

  /**
   * 省份
   */
  private String province;

  /**
   * 城市
   */
  private String city;

  /**
   * 安全域 格式：局域网(浙江省/杭州市),大上海(上海)
   */
  private String securityZone;

}
