package com.dbappsecurity.aas.module.agent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.agent.entity.AgentMetric;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricMaxAndAvgTrendVO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricQueryDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricVO;
import java.util.Collection;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.mapping.ResultSetType;
import org.apache.ibatis.session.ResultHandler;

/**
 * Agent性能数据 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2023/10/18 17:11:00
 */
@Mapper
@DS("clickhouse")
public interface AgentMetricMapper extends BaseMapper<AgentMetric> {

  /**
   * 获取指定统计时间点的性能数据
   *
   * @param latestSampleTime
 * @param agentIds
   * @return java.util.List<com.dbappsecurity.aas.module.agent.entity.AgentMetricVO>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 10:34
  */
  List<AgentMetricVO> findAgentLatestMetricList(@Param("latestSampleTime") long latestSampleTime,
      @Param("agentIds") Collection<Long> agentIds);

  /**
   * 查询性能指标集合
   *
   * @param agentMetricQueryDTO
   * @param handler
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/11/1 19:40
  */
  @Options(resultSetType = ResultSetType.FORWARD_ONLY,fetchSize = Integer.MIN_VALUE)
  void getAgentPerformanceMetricList(@Param("agentMetricQueryDTO")AgentMetricQueryDTO agentMetricQueryDTO,
      ResultHandler<AgentMetric> handler);

  /**
   * 查询获取性能趋势集合
   *
   * @param agentMetricQueryDTO	Agent性能指标查询参数
   * @return java.util.List<com.dbappsecurity.aas.module.agent.entity.AgentMetricMaxAndAvgTrendVO>
   * @throws
   * @author stream.shen
   * @date 2023/11/8 20:30
  */
  List<AgentMetricMaxAndAvgTrendVO> getAgentMetricMaxAndAvgTrendVOList(@Param("agentMetricQueryDTO")AgentMetricQueryDTO agentMetricQueryDTO);

}
