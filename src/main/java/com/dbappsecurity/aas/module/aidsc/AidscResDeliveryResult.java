package com.dbappsecurity.aas.module.aidsc;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Aidsc资源外送执行结果
 *
 * @author stream.shen
 * @ClassName AidscResDeliveryResult.java
 * @createTime 2025/8/18 15:18:00
 */
@Data
@Accessors(chain = true)
public class AidscResDeliveryResult implements Serializable {

  /**
   * 执行结果详情
   */
  private String execResultDesc;

  public AidscResDeliveryResult(String execResultDesc) {
    this.execResultDesc = execResultDesc;
  }
}
