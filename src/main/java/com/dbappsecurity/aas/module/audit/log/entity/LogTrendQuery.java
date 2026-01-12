package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.text.CharSequenceUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * 日志趋势查询查询实体类
 *
 * @author stream.shen
 * @ClassName LogTrendQuery.java
 * @createTime 2023/9/20 9:35:00
 */
@Data
public class LogTrendQuery {

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围开始时间戳(startTime)不能为空或null")
  private String startTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   * <p>必须
   */
  @NotBlank(message = "查询范围结束时间戳(endTime)不能为空或null")
  private String endTime;

  /**
   * 趋势图间隔标识
   */
  @Pattern(regexp = "^([0-9]*)([shdwmy]|min)$",message = "趋势图间隔标识错误")
  private String interval;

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
