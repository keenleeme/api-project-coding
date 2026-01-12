package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import lombok.Data;

import java.util.List;
import lombok.experimental.Accessors;

/**
 * 敏感数据特征分布视图类
 *
 * @author zhen.li
 * @ClassName SensitiveDataDistributionVO.java
 * @createTime 2022/11/21 19:38:00
 */
@Data
@Accessors(chain = true)
public class SensitiveDataDistributionVO {

  /**
   * API 敏感数据特征分布
   */
  private List<ReportChart> apiSensitiveDataDistribution;

}
