package com.dbappsecurity.aas.module.aidsc;

import java.util.List;
import lombok.Data;

/**
 * Aidsc根据ipPort获取对应appId查询类
 *
 * @author stream.shen
 * @ClassName AidscAppIdByIpPortQuery.java
 * @createTime 2025/8/12 10:39:00
 */
@Data
public class AidscAppIdByIpPortQuery {

  /**
   * IP端口集合
   * IP和端口之间用_连接
   */
  private List<String> ipPorts;

}
