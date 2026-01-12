package com.dbappsecurity.aas.module.terminate.query.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 终止查询业务类
 *
 * @author zhen.li
 * @ClassName TerminateQueryBO.java
 * @createTime 2023/8/9 15:53:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TerminateQueryBO {

  /**
   * 请求ID
   */
  @NotBlank(message = "请求ID不能为空")
  private String requestId;

}
