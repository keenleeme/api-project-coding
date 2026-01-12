package com.dbappsecurity.aas.module.terminate.query.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 终止查询展示类
 *
 * @author zhen.li
 * @ClassName TerminateQueryVO.java
 * @createTime 2023/8/9 15:53:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TerminateQueryVO implements Serializable {

  /**
   * 请求ID
   */
  private String requestId;

  /**
   * 终止查询结果信息
   */
  private String resultMsg;

}
