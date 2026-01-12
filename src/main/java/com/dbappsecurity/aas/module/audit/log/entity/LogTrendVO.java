package com.dbappsecurity.aas.module.audit.log.entity;

import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 日志趋势图视图类
 *
 * @author stream.shen
 * @ClassName LogTrendVO.java
 * @createTime 2023/9/20 9:55:00
 */
@Data
@Accessors(chain = true)
public class LogTrendVO implements Serializable {

  /**
   * 审计日志访问趋势集合
   */
  List<TrendVO> auditLogTrends;

  /**
   * 告警日志访问趋势集合
   */
  List<TrendVO> alarmLogTrends;

}
