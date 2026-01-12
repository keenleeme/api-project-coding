package com.dbappsecurity.aas.module.device.intf;

import com.dbappsecurity.aas.common.json.CommaList;
import java.io.Serializable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName NetworkManagerEnable.java
 * @Description 网络关键-启禁用-实体类
 * @createTime 2020/3/23 9:06:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class NetworkInterfaceBatchEdit implements Serializable {

  /**
   * 网卡名称，多个网卡用逗号隔开
   */
  @CommaList
  @NotEmpty(message = "网卡名称不能为 空 或 null")
  private String netIntfName;

  /**
   * 网卡是否启用
   */
  @NotNull(message = "网卡是否开启标识必填")
  private Boolean netIntfEnable;
}
