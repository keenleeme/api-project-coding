package com.dbappsecurity.aas.module.device.ssh;

import lombok.*;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * SSH端口状态-查询
 *
 * @author ning.liu
 * @ClassName SshPortStatusDto.java
 * @createTime 2022/7/8 10:00:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SshPortStatusQuery {
  /**
   * 端口状态，0-关闭， 1-开启
   */
  @Min(value = 0)
  @Max(value = 1)
  Integer sshPortStatus;
}
