package com.dbappsecurity.aas.module.system.tcpdump.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * tcpdump列表
 *
 * @author zhen.li
 * @createTime 2025-09-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_tcpdump_list")
public class TcpdumpList extends Model<TcpdumpList> {

  @Serial
  private static final long serialVersionUID = 3209660510460306723L;

  /**
   * 唯一ID
   */
  @TableId(value = "id", type = IdType.ASSIGN_ID)
  private String id;

  /**
   * 文件名
   */
  @TableField("file_name")
  private String fileName;

  /**
   * MD5
   */
  @TableField("md5")
  private String md5;

  /**
   * 状态
   */
  @TableField("status")
  private Integer status;

  /**
   * 文件大小
   */
  @TableField("size")
  private String size;/**

   * 抓包网口名称
   */
  @TableField("network_name")
  private String networkName;

  /**
   * 抓包过滤串
   */
  @TableField("filter_string")
  private String filterString;

  /**
   * 最大抓包时间
   */
  @TableField("max_tcpdump_time")
  private Long maxTcpdumpTime;

  /**
   * 最大抓包文件大小
   */
  @TableField("max_tcpdump_file_size")
  private Long maxTcpdumpFileSize;

  /**
   * 抓包开始时间
   */
  @JsonIgnore
  @TableField(value = "start_time")
  private LocalDateTime startTime;

  /**
   * 剩余时间（单位：秒）
   */
  @TableField(exist = false)
  private long leftTime;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否已删除:1-是、0-否
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  public static final String ID = "id";

  public static final String FILE_NAME = "file_name";

  public static final String MD5 = "md5";

  public static final String STATUS = "status";

  public static final String SIZE = "size";

  public static final String NETWORK_NAME = "network_name";

  public static final String FILTER_STRING = "filter_string";

  public static final String MAX_TCPDUMP_TIME = "max_tcpdump_time";

  public static final String MAX_TCPDUMP_FILE_SIZE = "max_tcpdump_file_size";

  public static final String START_TIME = "start_time";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.id;
  }

}
