package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

/**
 * Agent数据连接在Redis中存放的信息
 *
 * 此类中存放基本类型，以避免空值
 *
 * @author spike.wang
 * @ClassName AgentRedisDataEntity.java
 * @createTime 2023/10/25 15:31:00
 */
@Data
@RedisHash("AGENT:DATA")
public class AgentRedisDataEntity {

  @Id
  private String agentIp;

  private double connectionTime;

  private double flow;

  private double lastReceiveTime;

  /**
   * 把当前信息填充到AgentMetric对象中
   *
   * @param agentMetric 填充到的AgentMetric对象
   *
   * @author spike.wang
   * @date 2023/11/1 10:04
   */
  public void toAgentMetric(AgentMetric agentMetric) {
    //采集到的connectionTime是个小数，取整数部分。采集到的connectionTime的单位是秒，转毫秒
    agentMetric.setAgentConnectionTime((long) (this.connectionTime * 1000L))
        .setAgentFlow(this.flow)
        .setAgentLastReceiveTime((long) (this.lastReceiveTime * 1000L));
  }


}
