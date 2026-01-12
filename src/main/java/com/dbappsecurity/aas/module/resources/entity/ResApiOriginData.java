package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 应用资源原始数据表
 *
 *
 * @author zhen.li

 * @createTime 2023/05/17 09:41:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_api_origin_data")
public class ResApiOriginData extends Model<ResApiOriginData> {

  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(value = "id", type = IdType.ASSIGN_ID)
  private String id;

  /**
   * APP主键ID
   */
  @TableField(value = "api_id")
  private String apiId;

  /**
   * 源IP，多个用 ‘,’ 连接
   */
  @TableField("sip")
  private String sip;

  /**
   * 响应码，多个用 ‘,’ 连接
   */
  @TableField("rsp_code")
  private String rspCode;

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


  public static final String ID = "id";

  public static final String API_ID = "api_id";

  public static final String SIP = "sip";

  public static final String RSP_CODE = "rsp_code";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.apiId;
  }


  public Set<String> generateSipSet() {
    List<String> sipList = CharSequenceUtil.split(this.getSip(), ',');

    return new TreeSet<>(sipList);
  }

  public Set<String> generateRspCodeSet() {
    List<String> rspCodeList = CharSequenceUtil.split(this.getRspCode(), ',');

    return new TreeSet<>(rspCodeList);
  }


  public ResApiOriginData saveSipSet(Set<String> sipSet) {
    //去掉null元素
    sipSet.remove("");
    this.setSip(CollUtil.join(sipSet, ","));

    return this;
  }

  public ResApiOriginData saveRspCodeSet(Set<String> rspCodeSet) {
    //去掉null元素
    rspCodeSet.remove("");
    this.setRspCode(CollUtil.join(rspCodeSet, ","));
    return this;
  }

}
