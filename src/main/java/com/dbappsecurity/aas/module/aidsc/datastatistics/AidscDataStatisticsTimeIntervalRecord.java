package com.dbappsecurity.aas.module.aidsc.datastatistics;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据预统计时间周期范围值机器执行记录实体类
 *
 * @author stream.shen
 * @ClassName TimeInterval.java
 * @createTime 2023/3/4 9:36:00
 */
@Data
@Accessors(chain = true)
public class AidscDataStatisticsTimeIntervalRecord {

  /**
   * 开始时间(16位Unix时间戳)
   */
  private Long startTime;

  /**
   * 结束时间(16位Unix时间戳)
   */
  private Long endTime;

  /**
   * 成功发送数量
   */
  private long successSendCount;

  /**
   * 发送异常信息
   */
  private String errorDesc;

}
