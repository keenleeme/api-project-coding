package com.dbappsecurity.aas.module.resources.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * CK资源统计API转URL事件类
 *
 * @author stream.shen
 * @ClassName ResAggApiToUrlEvent.java
 * @createTime 2024/12/4 14:37:00
 */
@Data
@AllArgsConstructor
public class ResAggApiToUrlEvent {

  private Long urlId;

  private ResApiStatisticsAggBO aggBO;

}
