package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

/**
 * Agent控制连接在Redis中存放的信息
 *
 * 此类中存放基本类型，以避免空值
 *
 * @author spike.wang
 * @ClassName AgentRedisInfoEntity.java
 * @createTime 2023/10/23 23:37:00
 */
@Data
@RedisHash("AGENT:INFO")
public class AgentRedisInfoEntity {

  @Id
  private String agentIp;

  private double agentCpu;

  private double agentMem;

  private int agentSystemType;

  private String agentVersion;

  private long dropPackets;

  private double sysCpu;

  private double sysMem;

  private long agentReadIO;

  private long agentWriteIO;

  private long sysReadIO;

  private long sysWriteIO;

  /**
   * 把当前对象的信息填充到AgentMetric对象中
   *
   * @param agentMetric 填充到的AgentMetric对象
   *
   * @author spike.wang
   * @date 2023/11/1 10:06
   */
  public void toAgentMetric(AgentMetric agentMetric) {
    agentMetric.setAgentCpuUsage(this.agentCpu)
        .setAgentMemUsage(this.agentMem)
        .setAgentSystemType(this.agentSystemType)
        .setAgentVersion(this.agentVersion == null ? "" : this.agentVersion)
        .setAgentDropPackets(this.dropPackets)
        .setAgentSysCpuUsage(this.sysCpu)
        .setAgentSysMemUsage(this.sysMem)
        .setAgentReadIo(this.agentReadIO)
        .setAgentWriteIo(this.agentWriteIO)
        .setAgentSysReadIo(this.sysReadIO)
        .setAgentSysWriteIo(this.sysWriteIO);
  }

}
