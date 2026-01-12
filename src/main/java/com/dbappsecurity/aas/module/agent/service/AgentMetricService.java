package com.dbappsecurity.aas.module.agent.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentLatestMetricVO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetric;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricMaxAndAvgTrendVO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricNameEnum;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricQueryDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricResultVO;
import com.dbappsecurity.aas.module.agent.entity.AgentMetricTimePoint;
import com.dbappsecurity.aas.module.agent.mapper.AgentMetricMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.Collection;
import java.util.function.BiConsumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agent性能数据 服务类
 *
 * @author spike.wang
 * @createTime 2023/10/18 17:11:00
 */
@Slf4j
@Service
public class AgentMetricService extends ServiceImpl<AgentMetricMapper, AgentMetric> {

  private final AgentMetricTimeService agentMetricTimeService;

  private final AgentService agentService;

  public AgentMetricService(AgentMetricTimeService agentMetricTimeService, AgentService agentService) {
    this.agentMetricTimeService = agentMetricTimeService;
    this.agentService = agentService;
  }


  public AgentMetricResultVO metric(AgentMetricQueryDTO agentMetricQueryDTO) {
    return new AgentMetricResultVO()
        .setAgentId(agentMetricQueryDTO.getAgentId().get(0))
        .setAgentIp(
            Optional.ofNullable(agentService.getBaseMapper().selectById(agentMetricQueryDTO.getAgentId().get(0)))
                .orElseGet(Agent::new)
                .getAgentIp())
        .setStartTime(agentMetricQueryDTO.getStartTime())
        .setEndTime(agentMetricQueryDTO.getEndTime())
        .setMetrics(this.generateMetricsMap(agentMetricQueryDTO));
  }

  /**
   * 批量保存。此方法主要为了屏蔽事务，当前CK尚未开启事务，事务是实验性功能
   *
   * {@inheritDoc}
   */
  @Override
  @DS("clickhouse")
  @Transactional(propagation = Propagation.SUPPORTS)
  public boolean saveBatch(Collection<AgentMetric> entityList) {
    return super.saveBatch(entityList);
  }

  private static final Map<AgentMetricNameEnum, BiConsumer<AgentMetricTimePoint, AgentMetricMaxAndAvgTrendVO>> AGENT_METRIC_MAX_AND_AVG_TREND_VO_2_TIME_POINT_BICONSUMER_MAP = new HashMap<>() {{
    put(AgentMetricNameEnum.AGENT_CPU_USAGE,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentCpuUsageAvg())
            .setAgentMetricValueMax(v.getAgentCpuUsageMax()));
    put(AgentMetricNameEnum.AGENT_MEM_USAGE,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentMemUsageAvg())
            .setAgentMetricValueMax(v.getAgentMemUsageMax()));
    put(AgentMetricNameEnum.AGENT_DROP_PACKETS,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentDropPacketsAvg())
            .setAgentMetricValueMax(v.getAgentDropPacketsMax()));
    put(AgentMetricNameEnum.AGENT_SYS_CPU_USAGE,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentSysCpuUsageAvg())
            .setAgentMetricValueMax(v.getAgentSysCpuUsageMax()));
    put(AgentMetricNameEnum.AGENT_SYS_MEM_USAGE,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentSysMemUsageAvg())
            .setAgentMetricValueMax(v.getAgentSysMemUsageMax()));
    put(AgentMetricNameEnum.AGENT_READ_IO,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentReadIoAvg())
            .setAgentMetricValueMax(v.getAgentReadIoMax()));
    put(AgentMetricNameEnum.AGENT_WRITE_IO,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentWriteIoAvg())
            .setAgentMetricValueMax(v.getAgentWriteIoMax()));
    put(AgentMetricNameEnum.AGENT_SYS_READ_IO,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentSysReadIoAvg())
            .setAgentMetricValueMax(v.getAgentSysReadIoMax()));
    put(AgentMetricNameEnum.AGENT_SYS_WRITE_IO,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentSysWriteIoAvg())
            .setAgentMetricValueMax(v.getAgentSysWriteIoMax()));
    put(AgentMetricNameEnum.AGENT_FLOW,
        (p, v) -> p.setAgentMetricTime(v.getAgentMetricTime()).setAgentMetricValueAvg(v.getAgentFlowAvg())
            .setAgentMetricValueMax(v.getAgentFlowMax()));
  }};

  private Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> generateMetricsMap(
      AgentMetricQueryDTO agentMetricQueryDTO) {
    this.verifyTimeRange(agentMetricQueryDTO);
    this.generateInterval(agentMetricQueryDTO);
    Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> agentMetricNameEnumListMap =
        this.agentMetricMaxAndAvgTrendVOList2NameEnumTimePointListMap(
            this.getBaseMapper().getAgentMetricMaxAndAvgTrendVOList(agentMetricQueryDTO)
            , agentMetricQueryDTO.getAgentMetricName(), AGENT_METRIC_MAX_AND_AVG_TREND_VO_2_TIME_POINT_BICONSUMER_MAP);
    this.fillTrendData(agentMetricNameEnumListMap,agentMetricQueryDTO);
    return agentMetricNameEnumListMap;
  }

  /**
   * 将从数据库中查询到的性能指标趋势集合按照各项性能指标名称分组为趋势集合
   *
   * @param maxAndAvgTrendVOS	从数据库中查询到的性能指标趋势集合
   * @param agentMetricNames	性能指标枚举集合，用于保存需要提取的性能指标范围
   * @param nameEnumBiConsumerMap	用于保存各项性能指标对应从AgentMetricMaxAndAvgTrendVO对象中获取指定数据的行为map
   * @return java.util.Map<com.dbappsecurity.aas.module.agent.entity.AgentMetricNameEnum,java.util.List<com.dbappsecurity.aas.module.agent.entity.AgentMetricTimePoint>>
   * @throws
   * @author stream.shen
   * @date 2023/11/8 22:10
  */
  private Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> agentMetricMaxAndAvgTrendVOList2NameEnumTimePointListMap(
      List<AgentMetricMaxAndAvgTrendVO> maxAndAvgTrendVOS,
      List<AgentMetricNameEnum> agentMetricNames,
      Map<AgentMetricNameEnum, BiConsumer<AgentMetricTimePoint, AgentMetricMaxAndAvgTrendVO>> nameEnumBiConsumerMap) {

    if (CollectionUtil.isEmpty(maxAndAvgTrendVOS)) {
      return MapUtil.empty();
    }

    int size = maxAndAvgTrendVOS.size();
    Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> agentMetricNameEnumListMap = new HashMap<>();
    for (AgentMetricNameEnum nameEnum : agentMetricNames) {
      List<AgentMetricTimePoint> agentMetricTimePoints = new ArrayList<>(size);
      BiConsumer<AgentMetricTimePoint, AgentMetricMaxAndAvgTrendVO> consumer = nameEnumBiConsumerMap.get(nameEnum);
      if (consumer != null) {
        for (AgentMetricMaxAndAvgTrendVO maxAndAvgTrendVO : maxAndAvgTrendVOS) {
          AgentMetricTimePoint agentMetricTimePoint = new AgentMetricTimePoint();
          consumer.accept(agentMetricTimePoint, maxAndAvgTrendVO);
          agentMetricTimePoints.add(agentMetricTimePoint);
        }
        agentMetricNameEnumListMap.put(nameEnum, agentMetricTimePoints);
      }
    }
    return agentMetricNameEnumListMap;
  }

  public void fillTrendData(Map<AgentMetricNameEnum, List<AgentMetricTimePoint>> agentMetricNameEnumListMap,AgentMetricQueryDTO agentMetricQueryDTO) {
    for (Entry<AgentMetricNameEnum, List<AgentMetricTimePoint>> entry : agentMetricNameEnumListMap.entrySet()) {
      this.fillZeroData(entry.getValue(), agentMetricQueryDTO.getIntervalMicro(), agentMetricQueryDTO.getStartTime(),
          agentMetricQueryDTO.getEndTime());
    }
  }

  private void fillZeroData(List<AgentMetricTimePoint> agentMetricTimePoints, long intervalMicroSeconds, long startTime,
      long endTime) {
    int recordPointer = 0;
    for(long time = startTime; time < endTime; time += intervalMicroSeconds){
      if(recordPointer >= agentMetricTimePoints.size()){
        //已经到达数据终点，直接生成数据
        AgentMetricTimePoint zeroPoint = this.generateZeroPoint(time);
        agentMetricTimePoints.add(zeroPoint);
      }else {
        AgentMetricTimePoint point = agentMetricTimePoints.get(recordPointer);
        Long itemTime = point.getAgentMetricTime();
        if(itemTime != null && itemTime > time){
          //当前走到的时间小于报表项的时间，把当前时间直接生成一个空数据
          AgentMetricTimePoint zeroPoint = this.generateZeroPoint(time);
          agentMetricTimePoints.add(recordPointer,zeroPoint);
        }
      }
      ++recordPointer;
    }
  }

  private AgentMetricTimePoint generateZeroPoint(long time){
    AgentMetricTimePoint point = new AgentMetricTimePoint();
    point.setAgentMetricTime(time);
    point.setAgentMetricValueMax("0");
    point.setAgentMetricValueAvg("0");
    return point;
  }

  /**
   * 时间边界点取10s周期对齐
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/11/1 20:04
   */
  private void verifyTimeRange(AgentMetricQueryDTO agentMetricQueryDTO) {
    agentMetricQueryDTO.setStartTime(agentMetricQueryDTO.getStartTime() / 1000_0 * 1000_0L);
    agentMetricQueryDTO.setEndTime(agentMetricQueryDTO.getEndTime() / 1000_0 * 1000_0L);
  }

  /**
   * 根据起始时间和结束时间查获取用于数据库查询的间隔参数
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/11/8 22:09
   */
  private void generateInterval(AgentMetricQueryDTO agentMetricQueryDTO) {
    long duration = agentMetricQueryDTO.getEndTime() - agentMetricQueryDTO.getStartTime();
    String interval;
    long intervalMicro;
    if (duration <= 1000 * 60 * 10L) {
      //10分钟之内，10秒一个点
      interval = "INTERVAL 10 SECOND";
      intervalMicro = 1000 * 10L;
    } else if (duration <= 1000 * 60 * 60L) {
      //1小时之内，1分钟一个点
      interval = "INTERVAL 1 MINUTE";
      intervalMicro = 1000 * 60L;
    } else if (duration <= 1000 * 60 * 60 * 24 * 2L) {
      //2天之内，1小时一个点
      interval = "INTERVAL 1 HOUR";
      intervalMicro = 1000 * 60 * 60L;
    } else {
      //大于2天，1天一个点
      interval = "INTERVAL 1 DAY";
      intervalMicro = 1000 * 60 * 60 * 24L;
    }
    agentMetricQueryDTO.setInterval(interval)
        .setIntervalMicro(intervalMicro);
  }

  /**
   * 获取Agent最新的性能数据
   *
   * @param agentIds agent主键集合
   *
   * @return com.dbappsecurity.aas.module.agent.entity.AgentLatestMetricVO
   *
   * @author stream.shen
   * @date 2023/10/27 14:29
   */
  public AgentLatestMetricVO agentLatestMetric(Set<Long> agentIds) {
    long latestSampleTime = agentMetricTimeService.getLatestSampleTime();
    if (CollectionUtil.isNotEmpty(agentIds)) {
      return new AgentLatestMetricVO()
          .setAgentMetricTime(latestSampleTime)
          .setAgentMetricList(this.getBaseMapper().findAgentLatestMetricList(latestSampleTime, agentIds));
    } else {
      return new AgentLatestMetricVO()
          .setAgentMetricTime(latestSampleTime)
          .setAgentMetricList(CollectionUtil.empty(List.class));
    }
  }

}
