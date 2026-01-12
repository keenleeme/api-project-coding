package com.dbappsecurity.aas.module.distributed.config.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonValue;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 分布式配置同步项
 *
 * @author spike.wang
 * @createTime 2023/09/01 10:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_config_sync_item")
public class ConfigSyncItem extends Model<ConfigSyncItem> {

  private static final long serialVersionUID = 1L;

  /**
   * 配置同步项主键ID
   */
  @TableId(value = "sync_item_id", type = IdType.ASSIGN_ID)
  private String syncItemId;

  /**
   * 配置同步项类型：table表，file文件，feature特性
   */
  @TableField("sync_item_type")
  private SyncItemType syncItemType;

  /**
   * 配置同步项的名称，根据sync_item_type的不同，这里可以为表名、文件名、功能名
   */
  @TableField("sync_item_name")
  private String syncItemName;

  /**
   * 配置同步项的额外配置，可以为表的where条件，可以为功能配置
   */
  @TableField("sync_item_config")
  private String syncItemConfig;

  /**
   * 配置同步项的描述
   */
  @TableField("sync_item_desc")
  private String syncItemDesc;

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

  /**
   * 同步项：表 - 配置信息（从syncItemConfig解析出来）
   */
  @TableField(exist = false)
  private transient TableConfig tableConfig;

  /**
   * 获取从syncItemConfig中解析出来的同步表配置信息
   *
   * @return com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem.TableConfig 解析出来的同步表配置信息
   *
   * @author spike.wang
   * @date 2023/9/14 19:47
   */
  public TableConfig getTableConfig() {
    if (this.tableConfig == null && CharSequenceUtil.isNotBlank(this.syncItemConfig)) {
      TableConfig parsedConfig;
      //允许为json，允许单个where
      if (this.syncItemConfig.startsWith("{")) {
        parsedConfig = JSON.parseObject(this.syncItemConfig, TableConfig.class);
      } else {
        parsedConfig = new TableConfig().setWhere(this.syncItemConfig);
      }
      this.tableConfig = parsedConfig;
    }

    return this.tableConfig;
  }

  public static final String SYNC_ITEM_ID = "sync_item_id";

  public static final String SYNC_ITEM_TYPE = "sync_item_type";

  public static final String SYNC_ITEM_NAME = "sync_item_name";

  public static final String SYNC_ITEM_CONFIG = "sync_item_config";

  public static final String SYNC_ITEM_DESC = "sync_item_desc";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";


  @Override
  public Serializable pkVal() {
    return this.syncItemId;
  }

  /**
   * 同步项为表时的配置
   */
  @Data
  @Accessors(chain = true)
  public static class TableConfig {

    /**
     * 要排除的字段
     */
    private String excludeFields;

    /**
     * 要同步的表的where语句
     */
    private String where;

  }

  @AllArgsConstructor
  public enum SyncItemType {

    /**
     * 同步项类型：表
     */
    TABLE("table"),

    /**
     * 同步项类型：文件
     */
    FILE("file"),

    /**
     * 同步项类型：功能
     */
    FEATURE("feature");

    /**
     * 存储在数据库中的值
     */
    @Getter
    @JsonValue
    @EnumValue
    private final String typeValue;


  }

}
