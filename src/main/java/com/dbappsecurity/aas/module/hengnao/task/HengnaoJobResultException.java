package com.dbappsecurity.aas.module.hengnao.task;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * APi对接恒脑异常处理类
 *
 * @author zhen.li
 * @ClassName HengnaoJobResultException.java
 * @createTime 2024/4/1 16:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoJobResultException extends RuntimeException {

  /**
   * 执行结果标识：0-失败 1-成功
   */
  private final Integer resultState;

  /**
   * 执行结果详情
   */
  private final String resultDetail;

  public HengnaoJobResultException(Integer resultState, String resultDetail) {
    this.resultState = resultState;
    this.resultDetail = resultDetail;
  }
}
