package com.dbappsecurity.aas.module.dns;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * DNS 配置信息
 *
 * @author jia.dong
 * @version 1.0.0
 * @ClassName DnsConfig.java
 * @createTime 2020/3/20 9:39:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class DnsConfig implements Serializable {


  /**
   * 首选DNS
   */
  private String firstDns;

  /**
   * 备选DNS
   */
  private String secondDns;


}
