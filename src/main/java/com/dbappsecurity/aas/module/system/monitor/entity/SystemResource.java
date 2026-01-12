package com.dbappsecurity.aas.module.system.monitor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;

import com.dbappsecurity.aas.module.system.monitor.annotation.SystemResourceItemKey;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

/**
 *
 * system_resource
 * @author lion.li

 * @createTime 2023/09/15 15:55:00
 */
@Data
@FieldNameConstants
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("system_resource")
public class SystemResource extends Model<SystemResource> {

  private static final long serialVersionUID = 1L;
  @SystemResourceItemKey(column = "event_time",isDefaultQuery = false)
  @TableId(value = "event_time", type = IdType.AUTO)
  private String eventTime;
  @SystemResourceItemKey(column = "cpu_usage_rate")
  @TableField("cpu_usage_rate")
  private String cpuUsageRate;
  @SystemResourceItemKey(column = "memory_usage_rate")
  @TableField("memory_usage_rate")
  private String memoryUsageRate;
  @SystemResourceItemKey(column = "swap_usage_rate")
  @TableField("swap_usage_rate")
  private String swapUsageRate;
  @SystemResourceItemKey(column = "disk_usage_rate")
  @TableField("disk_usage_rate")
  private String diskUsageRate;
  @SystemResourceItemKey(column = "disk_write_speed")
  @TableField("disk_write_speed")
  private String diskWriteSpeed;
  @SystemResourceItemKey(column = "disk_read_speed")
  @TableField("disk_read_speed")
  private String diskReadSpeed;
  @SystemResourceItemKey(column = "net_send_speed")
  @TableField("net_send_speed")
  private String netSendSpeed;
  @SystemResourceItemKey(column = "net_recv_speed")
  @TableField("net_recv_speed")
  private String netRecvSpeed;
  @SystemResourceItemKey(column = "http_audit_speed")
  @TableField("http_audit_speed")
  private String httpAuditSpeed;
  @SystemResourceItemKey(column = "https_audit_speed")
  @TableField("https_audit_speed")
  private String httpsAuditSpeed;
  @SystemResourceItemKey(column = "eng_aud_load")
  @TableField("eng_aud_load")
  private String engAudLoad;
  @SystemResourceItemKey(column = "net_send_speed_detail",isDefaultQuery = false)
  @TableField("net_send_speed_detail")
  private String netSendSpeedDetail;
  @SystemResourceItemKey(column = "net_recv_speed_detail",isDefaultQuery = false)
  @TableField("net_recv_speed_detail")
  private String netRecvSpeedDetail;


  public static final String EVENT_TIME = "event_time";

  public static final String CPU_USAGE_RATE = "cpu_usage_rate";

  public static final String MEMORY_USAGE_RATE = "memory_usage_rate";

  public static final String SWAP_USAGE_RATE = "swap_usage_rate";

  public static final String DISK_USAGE_RATE = "disk_usage_rate";

  public static final String DISK_WRITE_SPEED = "disk_write_speed";

  public static final String DISK_READ_SPEED = "disk_read_speed";

  public static final String NET_SEND_SPEED = "net_send_speed";

  public static final String NET_RECV_SPEED = "net_recv_speed";

  public static final String HTTP_AUDIT_SPEED = "http_audit_speed";

  public static final String HTTPS_AUDIT_SPEED = "https_audit_speed";

  public static final String END_AUD_LOAD = "end_aud_load";

  public static final String NET_SEND_SPEED_DETAIL = "net_send_speed_detail";

  public static final String NET_RECV_SPEED_DETAIL = "net_recv_speed_detail";

  @Override
  public Serializable pkVal() {
      return this.eventTime;
  }

}
