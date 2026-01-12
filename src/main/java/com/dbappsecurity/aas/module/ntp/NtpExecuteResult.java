package com.dbappsecurity.aas.module.ntp;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * NTP同步执行结果
 *
 * @author spike.wang
 * @ClassName NtpExecuteResult.java
 * @createTime 2022/6/7 16:18:00
 */
@Data
@Accessors(chain = true)
public class NtpExecuteResult implements Serializable {

  /**
   * NTP同步耗时（毫秒）
   */
  private Long ntpSyncCost;

  /**
   * 服务器当前时间（Unix时间戳毫秒）
   */
  private Long systemTime;

}
