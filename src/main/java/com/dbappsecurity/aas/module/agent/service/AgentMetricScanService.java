package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.config.AgentAppConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentMetric;
import com.dbappsecurity.aas.module.agent.entity.AgentRedisDataEntity;
import com.dbappsecurity.aas.module.agent.entity.AgentRedisInfoEntity;
import com.dbappsecurity.aas.module.agent.entity.AgentStateEnum;
import com.dbappsecurity.aas.module.agent.entity.AgentSystemTypeEnum;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.keyvalue.core.KeyValueOperations;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisKeyValueAdapter;
import org.springframework.data.redis.core.RedisKeyValueTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.mapping.RedisMappingContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Agent性能指标扫描服务
 *
 * @author spike.wang
 * @ClassName AgentMetricScanService.java
 * @createTime 2023/10/19 0:28:00
 */
@Slf4j
@Service
public class AgentMetricScanService {


  private final AgentService agentService;

  private final AgentMetricService agentMetricService;

  private final RedisKeyValueTemplate agentKeyValueOperations;

  private final AgentMetricTimeService agentMetricTimeService;

  private final AgentAppConfig agentAppConfig;

  public AgentMetricScanService(AgentService agentService, AgentMetricService agentMetricService,
      AgentRedisConnectionFactoryWrapper agentRedisConnectionFactoryWrapper, KeyValueOperations keyValueOperations,
      AgentMetricTimeService agentMetricTimeService, AppConfig appConfig) {
    this.agentService = agentService;
    this.agentMetricService = agentMetricService;
    this.agentMetricTimeService = agentMetricTimeService;
    this.agentAppConfig = appConfig.getAgent();
    this.agentKeyValueOperations = this.buildAgentRedisKVTemplate(agentRedisConnectionFactoryWrapper,
        keyValueOperations);
  }

  /**
   * 构建Agent扫描Redis时使用的RedisKeyValueTemplate
   *
   * @param agentRedisConnectionFactoryWrapper 项目中已有的agent连接包装器
   * @param keyValueOperations                 项目中已有的keyValueOperations
   *
   * @return org.springframework.data.redis.core.RedisKeyValueTemplate 构建出来的新的RedisKeyValueTemplate，仅供Redis扫描使用
   *
   * @author spike.wang
   * @date 2023/11/1 10:10
   */
  public RedisKeyValueTemplate buildAgentRedisKVTemplate(
      AgentRedisConnectionFactoryWrapper agentRedisConnectionFactoryWrapper,
      KeyValueOperations keyValueOperations) {
    RedisConnectionFactory connectionFactory = agentRedisConnectionFactoryWrapper.getWrapped();
    StringRedisTemplate stringRedisTemplate = new StringRedisTemplate(connectionFactory);

    return new RedisKeyValueTemplate(
        new RedisKeyValueAdapter(stringRedisTemplate),
        (RedisMappingContext) keyValueOperations.getMappingContext()
    );
  }


  /**
   * 采集Redis主逻辑。根据已存在的agent列表，扫描Redis。根据扫描结果更新agent的状态、操作系统类型、版本，记录agent性能数据
   *
   * @author spike.wang
   * @date 2023/11/1 10:33
   */
  @Scheduled(cron = "#{@agentMetricTimeService.getSampleCronExpression()}")
  public void sample() {
    //根据当前时间，获取根据整点对齐之后的采样时间
    LocalDateTime alignedSampleTime = this.agentMetricTimeService.getCurrentAlignedSampleTime();

    //从数据库中拉出所有的Agent。只拉ID、IP、版本、状态等基本信息，减少数据量大小。一台机器的Agent通常不会上千，因此全量拉入内存占用不大
    List<Agent> agentList;
    try {
      agentList = this.agentService.listAgentWithBasic();
    } catch (Exception e) {
      log.warn("查询全量Agent列表失败，无法从Redis中扫描Agent状态，本次扫描放弃", e);
      return;
    }
    if (CollUtil.isEmpty(agentList)) {
      return;
    }

    //采样时间毫秒，用于写入性能数据
    long sampleTimeMs = LocalDateTimeUtil.toEpochMilli(alignedSampleTime);

    //本次扫描出来的Agent性能数据列表，待批量入库CK
    List<AgentMetric> agentMetrics = new ArrayList<>(agentList.size());

    for (Agent agent : agentList) {
      String agentIp = agent.getAgentIp();
      //采集控制连接信息
      Optional<AgentRedisInfoEntity> agentInfoEntity = this.fetchRedisData(agentIp, AgentRedisInfoEntity.class);
      //采集数据连接信息
      Optional<AgentRedisDataEntity> agentDataEntity = this.fetchRedisData(agentIp, AgentRedisDataEntity.class);

      //更新agent的版本、操作系统类型基本信息
      try {
        this.updateAgentBasicInfo(agent, agentInfoEntity);
      } catch (Exception e) {
        log.warn("更新Agent {} 的版本信息和操作系统类型失败，已忽略", agent.getAgentId(), e);
      }

      //根据两个连接是否存在，计算agent的状态
      AgentStateEnum agentStateEnum = this.calculateAgentState(agentInfoEntity, agentDataEntity);
      //根据状态转移图，以及其他信息，判断agent状态是否需要更新到数据库中
      if (this.canTransferState(agent, agentStateEnum, alignedSampleTime)) {
        try {
          this.agentService.updateStateFromScan(agent, agentStateEnum);
        } catch (Exception e) {
          log.warn("更新Agent {} 的状态信息失败，已忽略", agent.getAgentId(), e);
        }
      }

      //根据控制连接信息和数据连接信息，构建Agent性能数据，暂存到列表中，后续统一入库
      Optional<AgentMetric> agentMetricOptional = this.buildAgentMetric(agent, sampleTimeMs, agentInfoEntity,
          agentDataEntity);
      agentMetricOptional.ifPresent(agentMetrics::add);
    }

    //批量保存性能数据
    try {
      this.agentMetricService.saveBatch(agentMetrics);
      //记录一下最新的采样时间，供查询时拉取最新采样数据使用
      this.agentMetricTimeService.setLatestSampleTime(sampleTimeMs);
    } catch (Exception e) {
      log.warn("批量保存{}条Agent性能数据失败，已忽略", agentMetrics.size(), e);
    }
  }

  /**
   * 从Redis中拉取Agent的性能数据信息
   *
   * @param agentIp     Agent的IP
   * @param entityClass 要拉取的实体
   *
   * @return java.util.Optional<T> 从Redis中拉取到的数据信息实体
   *
   * @author spike.wang
   * @date 2023/11/1 11:44
   */
  private <T> Optional<T> fetchRedisData(String agentIp, Class<T> entityClass) {
    try {
      return this.agentKeyValueOperations.findById(agentIp, entityClass);
    } catch (Exception e) {
      log.warn("Agent {} 的Redis数据采集失败", agentIp, e);
      return Optional.empty();
    }
  }

  /**
   * 根据控制连接和数据连接状态计算Agent的状态
   *
   * @param agentInfoEntityOptional 控制连接信息
   * @param agentDataEntityOptional 数据连接信息
   *
   * @return com.dbappsecurity.aas.module.agent.entity.AgentStateEnum 计算出来的Agent状态
   *
   * @author spike.wang
   * @date 2023/11/1 11:45
   */
  private AgentStateEnum calculateAgentState(Optional<AgentRedisInfoEntity> agentInfoEntityOptional,
      Optional<AgentRedisDataEntity> agentDataEntityOptional) {
    boolean infoPresent = agentInfoEntityOptional.isPresent();
    boolean dataPresent = agentDataEntityOptional.isPresent();
    AgentStateEnum agentState;
    if (infoPresent && dataPresent) {
      //控制连接和数据连接都存在：正常运行
      agentState = AgentStateEnum.RUNNING;
    } else if (infoPresent) {
      //控制连接存在，数据连接不存在：数据连接异常
      agentState = AgentStateEnum.DATA_LINK_ERROR;
    } else if (dataPresent) {
      //控制连接不存在，数据连接存在：控制连接异常
      agentState = AgentStateEnum.CONFIG_LINK_ERROR;
    } else {
      //控制连接不存在，数据连接不存在：连接异常
      agentState = AgentStateEnum.LINK_ERROR;
    }

    return agentState;
  }

  /**
   * 构建Agent性能数据实体。如果控制连接和数据连接均不存在，则不会构建Agent性能数据实体。
   *
   * @param agent                   当前处理的Agent
   * @param timestamp               采样时间戳
   * @param agentInfoEntityOptional 控制连接信息
   * @param agentDataEntityOptional 数据连接信息
   *
   * @return java.util.Optional<com.dbappsecurity.aas.module.agent.entity.AgentMetric> 构建出来的Agent性能数据实体
   *
   * @author spike.wang
   * @date 2023/11/1 11:49
   */
  private Optional<AgentMetric> buildAgentMetric(Agent agent, long timestamp,
      Optional<AgentRedisInfoEntity> agentInfoEntityOptional,
      Optional<AgentRedisDataEntity> agentDataEntityOptional) {
    AgentMetric agentMetric = null;

    //填充控制连接信息
    if (agentInfoEntityOptional.isPresent()) {
      agentMetric = new AgentMetric();
      agentInfoEntityOptional.get().toAgentMetric(agentMetric);
    }

    //填充数据连接信息
    if (agentDataEntityOptional.isPresent()) {
      if (agentMetric == null) {
        agentMetric = new AgentMetric();
      }
      agentDataEntityOptional.get().toAgentMetric(agentMetric);
    }

    if (agentMetric != null) {
      //填充基础信息
      agentMetric.setAgentId(agent.getAgentId())
          .setAgentIp(agent.getAgentIp())
          .setAgentMetricTime(timestamp);
    }

    return Optional.ofNullable(agentMetric);
  }

  /**
   * 更新Agent基础信息：版本号、操作系统类型
   *
   * @param agent                   当前正在处理的Agent
   * @param agentInfoEntityOptional Agent控制连接信息
   *
   * @author spike.wang
   * @date 2023/11/1 11:51
   */
  private void updateAgentBasicInfo(Agent agent, Optional<AgentRedisInfoEntity> agentInfoEntityOptional) {
    if (agentInfoEntityOptional.isEmpty()) {
      //没有控制连接信息，则不需要做任何处理
      return;
    }

    //是否需要把Agent信息入库。当更新了版本号或操作系统类型时，则需要入库
    boolean agentBasicInfoUpdate = false;

    AgentRedisInfoEntity agentRedisInfoEntity = agentInfoEntityOptional.get();

    //Agent版本号。和数据库中不相等，则更新
    String agentVersion = agentRedisInfoEntity.getAgentVersion();
    String existingVersion = agent.getAgentVersion();
    if (!CharSequenceUtil.equals(agentVersion, existingVersion)) {
      agent.setAgentVersion(agentVersion);
      agentBasicInfoUpdate = true;
    }

    //Agent操作系统类型。和数据库中不相等，则更新
    int agentSystemTypeCode = agentRedisInfoEntity.getAgentSystemType();
    Optional<AgentSystemTypeEnum> systemTypeEnumOptional = AgentSystemTypeEnum.getByCode(agentSystemTypeCode);
    if (systemTypeEnumOptional.isPresent()) {
      AgentSystemTypeEnum agentSystemTypeEnum = systemTypeEnumOptional.get();
      AgentSystemTypeEnum existingSystemType = agent.getAgentSystemType();
      if (existingSystemType != agentSystemTypeEnum) {
        agent.setAgentSystemType(agentSystemTypeEnum);
        agentBasicInfoUpdate = true;
      }
    }

    //存在信息更新，入库
    if (agentBasicInfoUpdate) {
      this.agentService.updateBasicInfo(agent);
    }
  }

  /**
   * 判断是否可以做状态转移
   *
   * @param agent      正在更新的agent
   * @param newState   要转移的新状态
   * @param sampleTime 采样时间
   *
   * @return boolean true - 可以进行状态转移，false - 不可以进行状态转移
   *
   * @author spike.wang
   * @date 2023/11/1 15:35
   */
  private boolean canTransferState(Agent agent, AgentStateEnum newState, LocalDateTime sampleTime) {
    AgentStateEnum oldState = agent.getAgentClientState();
    if (newState == oldState) {
      //状态没有变化，不需要更新状态
      return false;
    }
    //判断状态转移图是否允许这样转移
    if (!AgentStateTransferChecker.canTransferStateByScan(oldState, newState)) {
      log.debug("Agent {}的状态转移{} -> {}不满足转移图，不去更新agent状态", agent.getAgentId(), oldState, newState);
      return false;
    }

    //如果曾经对此agent做出变更，比如修改配置、修改状态等，则屏蔽一段时间内此agent的状态变化。这里判断一下修改时间是否超过屏蔽时间
    Duration redisStateBlockTimeAfterCommand = this.agentAppConfig.getRedisStateBlockTimeAfterCommand();
    LocalDateTime agentLastControlTime = agent.getAgentLastControlTime();
    if (agentLastControlTime != null) {
      LocalDateTime unblockTime = agentLastControlTime.plus(redisStateBlockTimeAfterCommand);
      if (!sampleTime.isAfter(unblockTime)) {
        log.debug("Agent {}的状态修改阻止时间{}还未到，不去更新agent状态", agent.getAgentId(), unblockTime);
        return false;
      }
    }

    return true;
  }


}
