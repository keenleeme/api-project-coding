package com.dbappsecurity.aas.module.device.ssh;

import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 设备-SSH登陆key
 *
 * @author ning.liu
 * @ClassName SshPortStatusDto.java
 * @createTime 2022/7/6 20:00:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SshKeyDto implements Serializable {
  /**
   * sshKey
   */
  String sshKey;
}
