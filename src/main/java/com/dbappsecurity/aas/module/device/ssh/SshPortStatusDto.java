package com.dbappsecurity.aas.module.device.ssh;

import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 设备-SSH端口状态-出参
 *
 * @author ning.liu
 * @ClassName SshPortStatusDto.java
 * @createTime 2022/7/6 13:44:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SshPortStatusDto implements Serializable {
  /**
   * SSH端口状态，0未开放，1已开放
   */
  Integer sshPortStatus;
  /**
   * 是否支持修改，true支持 false不支持
   */
  Boolean sshPortCanModify;
  /**
   * 不允许修改原因
   */
  String sshPortReason;
}
