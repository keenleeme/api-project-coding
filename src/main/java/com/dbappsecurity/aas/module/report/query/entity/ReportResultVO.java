package com.dbappsecurity.aas.module.report.query.entity;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import lombok.Getter;

/**
 * 报表结果视图对象
 *
 * @author spike.wang
 * @ClassName ReportResultVO.java
 * @createTime 2022/6/20 10:51:00
 */
public class ReportResultVO implements Serializable {

  /**
   * 结果数据动态数组
   */
  @Getter(onMethod_ = {@JsonAnyGetter})
  private final transient Map<String, Object> resultDataMap;

  public ReportResultVO() {
    this.resultDataMap = new TreeMap<>();
  }

  /**
   * 增加报表查询结果
   *
   * @param reportDataCode 报表数据编码
   * @param reportData     报表数据
   *
   * @author spike.wang
   * @date 2022/6/21 10:22
   */
  public void addResult(String reportDataCode, Object reportData) {
    if (reportData != null) {
      this.resultDataMap.put(reportDataCode, reportData);
    }
  }

}
