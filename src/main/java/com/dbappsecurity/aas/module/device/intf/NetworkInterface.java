package com.dbappsecurity.aas.module.device.intf;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName NetWorkPortManager.java
 * @Description 网口管理实体类
 * @createTime 2020/3/18 11:51:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class NetworkInterface implements Serializable {

  /**
   * 网卡名称
   */
  @NotBlank(message = "网卡名称必填")
  private String netIntfName;

  /**
   * 网卡别名（admin为管理口，biz为业务口）
   */
  private String netIntfAlias;

  /**
   * IPv4地址
   */
  private String netIpv4;

  /**
   * 网络掩码
   */
  private String netMask;

  /**
   * IPv4网关
   */
  private String netIpv4Gateway;

  /**
   * 网卡MTU
   */
  private String netIntfMTU;

  /**
   * 网卡是否启用
   */
  private Boolean netIntfEnable;

  /**
   * 网卡MAC地址
   */
  private String netIntfMac;

  /**
   * 链路是否正常
   */
  private Boolean netLinkUp;

  /**
   * 网卡类型
   */
  private NetIntfTypeEnum netIntfType;

  /**
   * 网卡速率
   */
  private String netIntfSpeed;

  /**
   * IPv6是否是自动设置
   */
  private Boolean netIpv6AutoConf;

  /**
   * IPv6地址
   */
  private String netIpv6;

  /**
   * IPv6地址前缀
   */
  private String netIpv6Prefix;

  /**
   * IPv6网关
   */
  private String netIpv6Gateway;

  /**
   * 网卡类型
   */
  @Getter
  @AllArgsConstructor
  public enum NetIntfTypeEnum {
    /**
     * 电口
     */
    FIBER("fiber"),
    /**
     * 光口
     */
    CABLE("cable");

    @EnumValue
    @JsonValue
    private final String value;

    @Override
    public String toString() {
      return this.value;
    }
  }
}
