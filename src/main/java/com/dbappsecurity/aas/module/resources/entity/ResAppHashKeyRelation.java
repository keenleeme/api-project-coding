package com.dbappsecurity.aas.module.resources.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 应用哈希值与应用ID的管理关系表
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_app_hash_key_relation")
public class ResAppHashKeyRelation extends Model<ResAppHashKeyRelation> {

  @Serial
  private static final long serialVersionUID = 3787715856279246769L;

  /**
   * 应用ID
   */
  @TableField(value = "app_id")
  private String appId;

  /**
   * 应用哈希值
   */
  @TableField(value = "hash_key")
  private String hashKey;

  /**
   * 应用哈希值原始字符串
   */
  @TableField(value = "raw_key")
  private String rawKey;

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

  public static final String APP_HASH_KEY_ID = "app_hash_key_id";

  public static final String APP_ID = "app_id";

  public static final String HASH_KEY = "hash_key";

  public static final String RAW_KEY = "raw_key";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.hashKey;
  }

}
