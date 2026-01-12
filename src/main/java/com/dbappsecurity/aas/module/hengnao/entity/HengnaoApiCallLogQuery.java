package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.hengnao.anntation.HengnaoApiDescStr;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import java.io.Serial;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API调用记录查询类
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallLogQuery.java
 * @createTime 2024/8/6 19:24:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class HengnaoApiCallLogQuery extends HengnaoApiCallLog {

  @Serial
  private static final long serialVersionUID = -3706285182811707428L;

  /**
   * 开始时间
   */
  private LocalDateTime startTime;

  /**
   * 结束时间
   */
  private LocalDateTime endTime;

  /**
   * 响应时间大于等于
   */
  private Integer costTimeGe;

  /**
   *  响应时间小于等于
   */
  private Integer costTimeLe;

  /**
   * 响应结果 1：成功 0：失败
   */
  private Integer hengnaoRspSuccess;

  /**
   * 恒脑接口描述 (用于统计查询)
   */
  @HengnaoApiDescStr
  private String hengnaoApiDescForStatistics;

  /**
   * 响应结果 1：成功 0：失败 (用于统计查询)
   */
  private Integer hengnaoRspSuccessForStatistics;

  @Valid
  @JsonUnwrapped
  Pages<HengnaoApiCallLogVO> page;

}
