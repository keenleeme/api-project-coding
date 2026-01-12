package com.dbappsecurity.aas.module.search.condition.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 视图查询
 *
 * @author zhen.li
 * @createTime 2024/03/04 19:27:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_search_condition")
public class SearchCondition extends Model<SearchCondition> {

  private static final long serialVersionUID = 1L;

  /**
   * ID
   */
  @TableId(value = "search_cond_id", type = IdType.ASSIGN_ID)
  private String searchCondId;

  /**
   * 查询条件名称名称
   */
  @TableField("search_cond_name")
  private String searchCondName;

  /**
   * 查询条件内容
   */
  @TableField("search_conditon")
  private String searchConditon;

  /**
   * 查询条件类型
   */
  @TableField("search_cond_type")
  private String searchCondType;

  /**
   * 查询条件来源
   */
  @TableField("search_cond_source")
  private String searchCondSource;

  /**
   * 查询条件创建时间
   */
  @TableField("search_cond_create_time")
  private Long searchCondCreateTime;

  /**
   * 查询条件排序
   */
  @TableField("search_cond_order")
  private Long searchCondOrder;

  /**
   * 用户ID
   */
  @TableField("user_id")
  private String userId;


  public static final String SEARCH_COND_ID = "search_cond_id";

  public static final String SEARCH_COND_NAME = "search_cond_name";

  public static final String SEARCH_CONDITON = "search_conditon";

  public static final String SEARCH_COND_TYPE = "search_cond_type";

  public static final String SEARCH_COND_SOURCE = "search_cond_source";

  public static final String SEARCH_COND_CREATE_TIME = "search_cond_create_time";

  public static final String SEARCH_COND_ORDER = "search_cond_order";

  public static final String USER_ID = "user_id";

  @Override
  public Serializable pkVal() {
    return this.searchCondId;
  }

}
