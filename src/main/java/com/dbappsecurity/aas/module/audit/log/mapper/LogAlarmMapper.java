package com.dbappsecurity.aas.module.audit.log.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmExportVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO;
import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAnalyzeQuery;
import com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityAlarmLogVO;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Mapper
@DS("clickhouse")
public interface LogAlarmMapper extends BaseMapper<AlarmLog> {

  /**
   * 告警日志分页查询
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO>
   *
   * @author stream.shen
   * @date 2022/5/5 14:52
   */
  Page<LogAlarmVO> findLogAlarmPage(@Param("page") Page page, @Param("query") LogAlarmQuery logAlarmQuery);

  /**
   * 告警名称选择下拉查询
   *
   * @return java.util.ArrayList<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/10/21 13:15
   */
  ArrayList<String> alarmNameSelect(@Param("query") LogAlarmQuery logAlarmQuery);

  Page<LogAlarmExportVO> exportAlarmLogPages(@Param("page") Page page, @Param("query") LogAlarmQuery logAlarmQuery);

  /**
   * 获取告警日志详情
   *
   * @param alarmId 告警日志ID
   *
   * @return com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO
   *
   * @author zhen.li
   * @date 2023/2/14 14:53
   */
  ArrayList<RiskFragilityAlarmLogVO> findLogAlarmById(@Param("alarmId") String alarmId);

  List<AlarmLog> findLogAlarmMatchTextById(@Param("alarmId") String alarmId);

  /**
   * 根据行为风险获取所有对应的auditIdAll
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2023/2/20 15:01
   */
  ArrayList<String> getAuditIdAllByRiskBehavior(@Param("query") LogAlarmQuery logAlarmQuery);

  Long riskBehaviorAnalyzeAuditIdNum(@Param("query") RiskBehaviorAnalyzeQuery query);

  ArrayList<String> riskBehaviorAnalyzeAuditIdAllList(@Param("query") RiskBehaviorAnalyzeQuery query);

  /**
   * 告警日志访问趋势集合
   *
   * @param intervalXUnit 时间间隔
   * @param startTime	开始时间
   * @param endTime	  结束时间
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.TrendVO>
   * @throws
   * @author stream.shen
   * @date 2023/9/20 11:04
  */
  List<TrendVO> alarmLogTrends(@Param("intervalXUnit") String intervalXUnit,@Param("startTime") Long startTime, @Param("endTime") Long endTime);

  /**
   * 获得行为风险访问应用关联的审计日志数量
   *
   * @param query	行为风险分析查询条件
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2024/9/30 15:27
  */
  Long findRiskBehaviorAppRelatedAuditLogNum(@Param("query") RiskBehaviorAnalyzeQuery query);
}
