package com.dbappsecurity.aas.module.dict.region.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 地域名称字典表
 *
 * @author zhen.li
 * @createTime 2023/05/25 19:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_dict_region")
public class DictRegion extends Model<DictRegion> {

  private static final long serialVersionUID = 1L;

  /**
   * 地域主键ID
   */
  @TableId(value = "region_dict_id", type = IdType.ASSIGN_ID)
  private String regionDictId;

  /**
   * 地域名称
   */
  @TableField(value = "region_dict_name")
  private String regionDictName;

  /**
   * 地域代码
   */
  @TableField("region_dict_code")
  private String regionDictCode;

  /**
   * 地域来源
   */
  @TableField("region_dict_source")
  private String regionDictSource;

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

  public static final String REGION_DICT_ID = "region_dict_id";

  public static final String REGION_DICT_NAME = "region_dict_name";

  public static final String REGION_DICT_CODE = "region_dict_code";

  public static final String REGION_DICT_SOURCE = "region_dict_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.regionDictId;
  }

}
