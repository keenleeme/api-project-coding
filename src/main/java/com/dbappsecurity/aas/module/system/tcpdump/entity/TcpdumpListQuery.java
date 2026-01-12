package com.dbappsecurity.aas.module.system.tcpdump.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * tcpdump查询参数实体类
 *
 * @author zhen.li
 * @createTime 2025-09-18
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TcpdumpListQuery {

  /**
   * 抓包文件名称
   */
  private String fileName;

  /**
   * 抓包任务状态 0 等待中 1 进行中 2 完成 3 失败 4 已停止
   */
  private Integer status;

  /**
   * 分页信息
   */
  @Valid
  @JsonUnwrapped
  private Pages pages;
}
