package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.resources.service.ResFileSizeConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 文件资源
 *
 * @author spike.wang
 * @createTime 2022/06/29 19:57:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_file")
public class ResFile extends Model<ResFile> {

  private static final long serialVersionUID = 1L;

  /**
   * 文件资源ID
   */
  @TableId(value = "file_res_id", type = IdType.ASSIGN_ID)
  private String fileResId;

  /**
   * 文件名称
   */
  @TableField("file_name")
  private String fileName;

  /**
   * 文件校验和
   */
  @TableField("file_checksum")
  private String fileChecksum;

  /**
   * 文件类型
   */
  @TableField("file_type")
  private String fileType;

  /**
   * 文件大小
   */
  @ExcelProperty(converter = ResFileSizeConverter.class)
  @TableField("file_size")
  private Long fileSize;

  /**
   * 文件路径
   */
  @JsonIgnore
  @TableField("file_path")
  private String filePath;

  /**
   * 发现时间
   */
  @OrderByField
  @TableField("discover_time")
  private LocalDateTime discoverTime;

  /**
   * 数据标签名称，多个以逗号分隔
   */
  @TableField(value = "data_tag_name", updateStrategy = FieldStrategy.NEVER)
  private String dataTagName;

  /**
   * 最近活跃时间
   */
  @OrderByField
  @TableField(value = "last_active_time",updateStrategy = FieldStrategy.NEVER)
  private LocalDateTime lastActiveTime;

  /**
   * 文件上传次数
   */
  @TableField("file_upload_count")
  private Long fileUploadCount;

  /**
   * 文件下载次数
   */
  @TableField("file_download_count")
  private Long fileDownloadCount;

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
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String FILE_RES_ID = "file_res_id";

  public static final String FILE_NAME = "file_name";

  public static final String FILE_CHECKSUM = "file_checksum";

  public static final String FILE_TYPE = "file_type";

  public static final String FILE_SIZE = "file_size";

  public static final String FILE_PATH = "file_path";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String DATA_TAG_NAME = "data_tag_name";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String FILE_UPLOAD_COUNT = "file_upload_count";

  public static final String FILE_DOWNLOAD_COUNT = "file_download_count";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.fileResId;
  }

}
