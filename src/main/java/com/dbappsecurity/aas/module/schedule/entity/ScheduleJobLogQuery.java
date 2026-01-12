package com.dbappsecurity.aas.module.schedule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import jakarta.validation.Valid;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 *
 * 定时任务日志记录表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ScheduleJobLogQuery {

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
