package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Agent性能数据
 *
 * @author spike.wang
 * @createTime 2023/10/18 17:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("agent_metric")
public class AgentMetric extends Model<AgentMetric> {

  private static final long serialVersionUID = 1L;

  /**
   * agent指标采集时间
   */
  // 这张表是agent_metric_time和agent_id联合主键，但Mybatis Plus不支持联合主键，拿这列当做假的主键
  @TableId(value = "agent_metric_time")
  private Long agentMetricTime;

  /**
   * agent的ID
   */
  @TableField("agent_id")
  private String agentId;

  /**
   * agent的IP
   */
  @TableField("agent_ip")
  private String agentIp;

  /**
   * agent的控制链路是否存在
   */
  @TableField("agent_info_exists")
  private Integer agentInfoExists;

  /**
   * agent的数据链路是否存在
   */
  @TableField("agent_data_exists")
  private Integer agentDataExists;

  /**
   * agent的CPU使用率
   */
  @TableField("agent_cpu_usage")
  private Double agentCpuUsage;

  /**
   * agent的内存使用率
   */
  @TableField("agent_mem_usage")
  private Double agentMemUsage;

  /**
   * agent的操作系统类型
   */
  @TableField("agent_system_type")
  private Integer agentSystemType;

  /**
   * agent版本号
   */
  @TableField("agent_version")
  private String agentVersion;

  /**
   * agent丢包数量
   */
  @TableField("agent_drop_packets")
  private Long agentDropPackets;

  /**
   * 操作系统CPU使用率
   */
  @TableField("agent_sys_cpu_usage")
  private Double agentSysCpuUsage;

  /**
   * 操作系统内存使用率
   */
  @TableField("agent_sys_mem_usage")
  private Double agentSysMemUsage;

  /**
   * agent的磁盘读取IO
   */
  @TableField("agent_read_io")
  private Long agentReadIo;

  /**
   * agent的磁盘写入IO
   */
  @TableField("agent_write_io")
  private Long agentWriteIo;

  /**
   * 操作系统的磁盘读取IO
   */
  @TableField("agent_sys_read_io")
  private Long agentSysReadIo;

  /**
   * 操作系统的磁盘写入IO
   */
  @TableField("agent_sys_write_io")
  private Long agentSysWriteIo;

  /**
   * agent连接建立时间
   */
  @TableField("agent_connection_time")
  private Long agentConnectionTime;

  /**
   * agent转发流量速率
   */
  @TableField("agent_flow")
  private Double agentFlow;

  /**
   * agent最后一次收包时间
   */
  @TableField("agent_last_receive_time")
  private Long agentLastReceiveTime;


  public static final String AGENT_METRIC_TIME = "agent_metric_time";

  public static final String AGENT_ID = "agent_id";

  public static final String AGENT_IP = "agent_ip";

  public static final String AGENT_INFO_EXISTS = "agent_info_exists";

  public static final String AGENT_DATA_EXISTS = "agent_data_exists";

  public static final String AGENT_CPU_USAGE = "agent_cpu_usage";

  public static final String AGENT_MEM_USAGE = "agent_mem_usage";

  public static final String AGENT_SYSTEM_TYPE = "agent_system_type";

  public static final String AGENT_VERSION = "agent_version";

  public static final String AGENT_DROP_PACKETS = "agent_drop_packets";

  public static final String AGENT_SYS_CPU_USAGE = "agent_sys_cpu_usage";

  public static final String AGENT_SYS_MEM_USAGE = "agent_sys_mem_usage";

  public static final String AGENT_READ_IO = "agent_read_io";

  public static final String AGENT_WRITE_IO = "agent_write_io";

  public static final String AGENT_SYS_READ_IO = "agent_sys_read_io";

  public static final String AGENT_SYS_WRITE_IO = "agent_sys_write_io";

  public static final String AGENT_CONNECTION_TIME = "agent_connection_time";

  public static final String AGENT_FLOW = "agent_flow";

  public static final String AGENT_LAST_RECEIVE_TIME = "agent_last_receive_time";

  @Override
  public Serializable pkVal() {
    return this.agentId;
  }

}
