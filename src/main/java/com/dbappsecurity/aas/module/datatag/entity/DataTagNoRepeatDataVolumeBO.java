package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 通过接口查询API审计存储的数据去重条数中间转换类
 *
 * @author dylan.zhang1
 * @ClassName DataTagNoRepeatDataVolumeBO.java
 * @createTime 2025/11/21 14:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagNoRepeatDataVolumeBO implements Serializable {

  /**
   * 审计ID
   */
  private String auditId;

  /**
   * 数据标签命中详情
   */
  private String dataTagHitDetails;

  /**
   * 在线数据最小时间
   */
  private long startTime;

  /**
   * 在线数据最大时间
   */
  private long endTime;

}
