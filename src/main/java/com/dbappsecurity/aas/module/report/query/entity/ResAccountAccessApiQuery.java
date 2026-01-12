package com.dbappsecurity.aas.module.report.query.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * 账号访问API查询类
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiQuery.java
 * @createTime 2023/9/21 11:09:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountAccessApiQuery extends SubstepQuery {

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
   * 账号资源ID
   */
  private String accountId;

  /**
   * API资源ID
   */
  private String apiId;

  private List<ResAccountVO> accountList;

  @Valid
  @JsonUnwrapped
  private Pages pages;

  public void setStartTime(String startTime) {
    if (CharSequenceUtil.isNotBlank(startTime) && NumberUtils.isCreatable(startTime)) {
      this.startTime = String.valueOf(Long.parseLong(startTime) * 1000L);
    }
  }

  public void setEndTime(String endTime) {
    if (CharSequenceUtil.isNotBlank(endTime) && NumberUtils.isCreatable(endTime)) {
      this.endTime = String.valueOf(Long.parseLong(endTime) * 1000L + 999L);
    }
  }

}
