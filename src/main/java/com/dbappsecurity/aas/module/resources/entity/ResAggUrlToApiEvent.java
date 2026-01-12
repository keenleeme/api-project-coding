package com.dbappsecurity.aas.module.resources.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * CK资源统计URL转API事件类
 *
 * @author stream.shen
 * @ClassName ResAggUrlToApiEvent.java
 * @createTime 2024/12/4 14:37:00
 */
@Data
@AllArgsConstructor
public class ResAggUrlToApiEvent {

  private Long apiId;

  private ResUrlStatisticsAggBO aggBO;

}
