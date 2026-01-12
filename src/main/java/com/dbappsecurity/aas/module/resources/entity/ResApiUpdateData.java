package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API资源更新数据表
 *
 * @author zhen.li
 * @createTime 2025/11/25 15:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_api_update_data")
public class ResApiUpdateData extends Model<ResApiUpdateData> {

  @Serial
  private static final long serialVersionUID = -5594232760071158435L;

  /**
   * 更新批次ID
   */
  @TableField(value = "batch_id")
  private String batchId;

  /**
   * API主键ID
   */
  @TableField(value = "api_id")
  private String apiId;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @TableField(value = "req_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @TableField(value = "rsp_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String rspDataTagName;

  /**
   * api部署域
   */
  @TableField(value = "api_dest_domain")
  private String apiDestDomain;

  /**
   * api访问域
   */
  @TableField(value = "api_src_domain")
  private String apiSrcDomain;

  /**
   * API类型
   */
  @TableField(value = "api_type", updateStrategy = FieldStrategy.NOT_NULL)
  private String apiType;

  /**
   * api返回类型
   */
  @TableField(value = "api_content_type")
  private String apiContentType;

  /**
   * api访问量
   */
  @OrderByField
  @TableField(value = "api_visit_num")
  private Long apiVisitNum;

  /**
   * 最近活跃时间
   */
  @TableField("last_active_time")
  private LocalDateTime lastActiveTime;

  /**
   * API去重数据量
   */
  @TableField("api_no_repeat_data_volume")
  private Long apiNoRepeatDataVolume;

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

  public static final String BATCH_ID = "batch_id";

  public static final String API_ID = "api_id";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String API_CONTENT_TYPE = "api_content_type";

  public static final String API_VISIT_NUM = "api_visit_num";

  public static final String API_DEST_DOMAIN = "api_dest_domain";

  public static final String API_SRC_DOMAIN = "api_src_domain";

  public static final String API_TYPE = "api_type";

  public static final String API_NO_REPEAT_DATA_VOLUME = "api_no_repeat_data_volume";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String IS_SCANNING_ASSETS = "is_scanning_assets";

  public static final String UPDATE_TIME = "update_time";

  @Override
  public Serializable pkVal() {
    return this.batchId;
  }

}
