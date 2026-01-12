package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 应用拆分规则前端传输类
 *
 * @author stream.shen
 * @ClassName ResAppSplitRuleDto.java
 * @createTime 2025/7/7 10:28:00
 */
@Data
public class ResAppSplitRuleDto {


  /**
   * 应用ID
   */
  @NotBlank(message = "应用ID不能为空")
  private String appId;

  /**
   * 应用拆分规则条件
   */
  @NotBlank(message = "应用拆分规则条件不能为空")
  private String appSplitRuleCondition;

  /**
   * 应用名称
   */
  @NotBlank(message = "应用名称不能为空")
  private String appName;

  /**
   * 应用状态 不重要/unimportant、确认/confirmed、关键/pivotal、/未标识/unidentified
   */
  @NotNull(message = "应用状态不能为空")
  private ResStatusEnum appStatus;

}
