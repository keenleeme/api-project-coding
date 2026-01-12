package com.dbappsecurity.aas.module.aidsc.delivery;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据安全管控平台请求结果对象
 *
 * @author stream.shen
 * @ClassName AidscResponseResult.java
 * @createTime 2022/9/3 17:08:00
 */
@Data
@Accessors(chain = true)
public class AidscResponseResult implements Serializable {

  /**
   * 数据安全管控平台测试结果 0-失败 1-成功
   */
  private Integer aidscTestResult;

  /**
   * 数据安全管控平台测试结果详情
   */
  private String aidscTestResultDetail;

}
