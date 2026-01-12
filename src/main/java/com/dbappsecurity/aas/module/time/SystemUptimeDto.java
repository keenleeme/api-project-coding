package com.dbappsecurity.aas.module.time;

import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 系统运行时间
 *
 * @author ning.liu
 * @ClassName SystemUptimeDto.java
 * @createTime 2022/7/6 13:44:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemUptimeDto implements Serializable {
  /**
   * 系统运行时间(秒)
   */
  private Long systemUptime;
}
