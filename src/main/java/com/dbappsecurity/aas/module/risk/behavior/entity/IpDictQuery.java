package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 网段查询条件对象
 *
 * @author stream.shen
 * @ClassName IpDictQuery.java
 * @createTime 2024/1/10 13:46:00
 */
@Data
@AllArgsConstructor
public class IpDictQuery{
  private boolean isReverse;
  private Set<String> ipEqSet;
  private  Set<IpBetween> ipBetweenSet;
  @Data
  @AllArgsConstructor
  public static class IpBetween{
    private String startIp;
    private String endIp;
  }
}
