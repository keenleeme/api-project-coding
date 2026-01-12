package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogFieldValuesQuery.LogFieldValuesGroup;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.AppIds2QueryConditionV2Converter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.groups.Default;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * 应用访问趋势查询条件对象
 *
 * @author stream.shen
 * @ClassName AppVisitNumQuery.java
 * @createTime 2023/9/8 16:18:00
 */
@Data
@Accessors(chain = true)
public class AppVisitNumQuery {

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围开始时间戳(startTime)不能为空或null",groups = {Default.class, LogFieldValuesGroup.class})
  private String startTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围结束时间戳(endTime)不能为空或null",groups = {Default.class,LogFieldValuesGroup.class})
  private String endTime;

  /**
   * 应用主键ID查询条件
   */
  @JsonProperty("appId")
  @JsonDeserialize(converter = AppIds2QueryConditionV2Converter.class)
  private List<AppIdQueryCondition> appIdQueryConditionList;

  /**
   * API主键(英文逗号隔开) 将转换为数据库查询用的API路径分片条件
   */
  @JsonProperty("apiId")
  @JsonDeserialize(converter = ApiIds2PathSegmentsConverter.class)
  private List<ApiPathQueryCondition> apiPathQueryConditionList;

  public void setStartTime(String startTime) {
    if (CharSequenceUtil.isNotBlank(startTime) && NumberUtils.isCreatable(startTime)) {
      this.startTime = String.valueOf(Long.parseLong(startTime) * 1000L);
    }
  }

  public void setEndTime(String endTime) {
    if (CharSequenceUtil.isNotBlank(endTime) && NumberUtils.isCreatable(endTime)) {
      this.endTime = String.valueOf(Long.parseLong(endTime) * 1000L+999L);
    }
  }

}
