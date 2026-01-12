package com.dbappsecurity.aas.module.datatag.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 数据标签校验测试用例执行结果
 *
 * @author stream.shen
 * @ClassName DataTagCheckResultVO.java
 * @createTime 2024/3/5 21:18:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class DataTagCheckResultVO implements Serializable {

  /**
   * 执行结果标识
   */
  private Integer dataTagCheckResultCode;

  /**
   * 执行结果说明
   */
  private String dataTagCheckResultDesc;



}
