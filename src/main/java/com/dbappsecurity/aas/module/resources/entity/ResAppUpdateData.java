package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serial;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用资源更新数据表 - 临时/staging
 *
 * @author zhen.li
 * @createTime 2025/11/26 15:34
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_app_update_data")
public class ResAppUpdateData extends Model<ResAppUpdateData> {

  @Serial
  private static final long serialVersionUID = -8048300728857104616L;

  /**
   * 更新批次ID（分区键）
   */
  @TableField(value = "batch_id")
  private String batchId;

  /**
   * 应用ID（int8）
   */
  @TableField(value = "app_id")
  private String appId;

  /**
   * 应用名称(自动识别)
   */
  @TableField(value = "app_name", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String appName;

  /**
   * 应用IP Port集合
   */
  @TableField(value = "app_ip_port")
  private String appIpPort;

  /**
   * 应用层协议
   */
  @TableField(value = "proto_app", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String protoApp;

  /**
   * 应用部署域
   */
  @TableField(value = "app_dest_domain")
  private String appDestDomain;

  /**
   * 应用访问域
   */
  @TableField(value = "app_src_domain")
  private String appSrcDomain;

  /**
   * 应用访问量
   */
  @TableField(value = "app_visit_num")
  private Long appVisitNum;

  /**
   * 最近活跃时间
   */
  @TableField(value = "last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @TableField(value = "req_data_tag_name")
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @TableField(value = "rsp_data_tag_name")
  private String rspDataTagName;

  /**
   * 是否出境(0-未出境 1-出境)
   */
  @TableField("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域(0-未出域 1-出域)
   */
  @TableField("is_depart_security_domain")
  private Integer isDepartSecurityDomain;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  @TableField("is_scanning_assets")
  private Integer isScanningAssets;

  /**
   * 修改时间
   */
  @TableField(value = "update_time")
  private LocalDateTime updateTime;

}