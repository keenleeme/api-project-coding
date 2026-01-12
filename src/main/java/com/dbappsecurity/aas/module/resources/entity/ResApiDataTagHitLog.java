package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.agkn.hll.HLL;

/**
 *
 * API资源数据标签命中记录
 *
 *
 * @author zhen.li

 * @createTime 2022/12/15 14:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_res_api_data_tag_hit_log")
public class ResApiDataTagHitLog extends Model<ResApiDataTagHitLog> {

  private static final long serialVersionUID = 1L;

  /**
   * API资源数据标签命中记录ID
   */
  @TableId(value = "res_api_data_tag_hit_log_id", type = IdType.ASSIGN_ID)
  private String resApiDataTagHitLogId;

  /**
   * API资源ID
   */
  @TableField("api_id")
  private Long apiId;

  /**
   * API资源数据标签命中详情
   */
  @TableField("res_api_data_tag_hit_detail")
  private String resApiDataTagHitDetail;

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
   * 是否被删除，0未被删除，1已被删除
   */
  @TableField("delete")
  private Integer delete;


  public static final String RES_API_DATA_TAG_HIT_LOG_ID = "res_api_data_tag_hit_log_id";

  public static final String API_ID = "api_id";

  public static final String RES_API_DATA_TAG_HIT_DETAIL = "res_api_data_tag_hit_detail";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETE = "delete";

  @Override
  public Serializable pkVal() {
      return this.resApiDataTagHitLogId;
  }


  public Map<String, HLL> generateTagNameHLLMapping() {
    if (CharSequenceUtil.isEmpty(this.resApiDataTagHitDetail)) {
      return new ConcurrentHashMap<>(0);
    }
    String toDetailJsonString = this.getResApiDataTagHitDetail();
    if (!JSON.isValidObject(toDetailJsonString)) {
      return new ConcurrentHashMap<>(0);
    }
    JSONObject detailObj = JSON.parseObject(toDetailJsonString);
    Map<String, HLL> dataTagDataHLLMapping = new ConcurrentHashMap<>(detailObj.size());
    for (String tagKey : detailObj.keySet()) {
      byte[] hllBytes = detailObj.getBytes(tagKey);
      HLL hll = HLL.fromBytes(hllBytes);
      dataTagDataHLLMapping.put(tagKey, hll);
    }

    return dataTagDataHLLMapping;
  }

}
