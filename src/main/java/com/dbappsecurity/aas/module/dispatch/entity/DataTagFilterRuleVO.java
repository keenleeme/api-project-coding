package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.json.JsonArray2ListConverter;
import com.dbappsecurity.aas.module.datatag.entity.DataTag;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据标签过滤规则视图类
 *
 * @author stream.shen
 * @ClassName DataTagFilterRuleVO.java
 * @createTime 2024/2/23 15:20:00
 */
@Data
@Accessors(chain = true)
public class DataTagFilterRuleVO implements Serializable {

  /**
   * 数据标签主键ID
   */
  private String dataTagId;

  /**
   * 数据标签过滤规则
   */
  @JsonProperty("FilterRuleList")
  @JsonSerialize(converter = JsonArray2ListConverter.class)
  private String dataTagFilterRule;

  public DataTagFilterRuleVO(DataTag dataTag) {
    this.dataTagId = dataTag.getDataTagId();
    this.dataTagFilterRule = dataTag.getDataTagFilterRule();
  }
}
