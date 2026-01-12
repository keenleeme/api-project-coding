package com.dbappsecurity.aas.module.report.query.entity;

import lombok.Data;

/**
 * 基础信息基础视图类
 *
 * @author stream.shen
 * @ClassName BaseInfoVO.java
 * @createTime 2022/7/5 21:29:00
 */
@Data
public class BaseInfoVO {

  /**
   * 查询起始时间(Unix毫秒)
   */
  private Long startTime;

  /**
   * 查询结束时间(Unix毫秒)
   */
  private Long endTime;

  /**
   * 报告生成时间(Unix毫秒)
   */
  private Long generateTime;

  public BaseInfoVO() {
    this.generateTime = System.currentTimeMillis();
  }

  public BaseInfoVO(ReportQueryDTO reportQueryDTO) {
    this.generateTime = System.currentTimeMillis();
    this.startTime = reportQueryDTO.getStartTime();
    this.endTime = reportQueryDTO.getEndTime();
  }
}
