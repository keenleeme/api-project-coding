package com.dbappsecurity.aas.module.aidsc;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Aidsc获取应用资源主键Id查询实体类
 *
 * @author stream.shen
 * @ClassName AidscResAppIdByConditionQuery.java
 * @createTime 2025/8/18 15:06:00
 */
@Data
@Accessors(chain = true)
public class AidscResAppIdByConditionQuery {

  /**
   * IP端口集合
   */
  private List<String> ipPorts;

}
