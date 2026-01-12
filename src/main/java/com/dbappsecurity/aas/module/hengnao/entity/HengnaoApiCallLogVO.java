package com.dbappsecurity.aas.module.hengnao.entity;

import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API接口调用展示类
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallLogVO.java
 * @createTime 2024/8/6 19:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class HengnaoApiCallLogVO extends HengnaoApiCallLog {

  /**
   * 响应结果 1：成功 0：失败
   */
  private Integer hengnaoRspSuccess;

  @Serial
  private static final long serialVersionUID = -584327722335106063L;
}
