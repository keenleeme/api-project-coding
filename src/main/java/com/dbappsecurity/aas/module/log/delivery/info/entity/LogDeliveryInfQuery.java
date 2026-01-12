package com.dbappsecurity.aas.module.log.delivery.info.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 日志外送接口分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class LogDeliveryInfQuery {


  /**
   * 日志外送接口配置ID：精确查询，多个ID用逗号隔开
   */
  @CommaList
  private String logDeliveryInfId;

  /**
   * 日志外送接口名称：前后模糊查询
   */
  @LikeEscape
  private String logDeliveryInfName;

  /**
   * 日志外送接口类型：精确查询，多个类型用逗号隔开
   */
  @CommaList
  private String logDeliveryInfType;

  /**
   * 查询范围开始时间戳（Unix毫秒）
   */
  private LocalDateTime startTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   */
  private LocalDateTime endTime;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
