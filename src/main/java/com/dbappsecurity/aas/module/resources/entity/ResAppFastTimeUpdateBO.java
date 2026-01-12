package com.dbappsecurity.aas.module.resources.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源更新时间轻量中间对象
 *
 * @author spike.wang
 * @ClassName ResAppFastTimeUpdateBO.java
 * @createTime 2022/6/29 21:07:00
 */
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class ResAppFastTimeUpdateBO {

  /**
   * 应用ID
   */
  private String appId;

  /**
   * 最后活跃时间（微秒）
   */
  private Long lastActiveTimeUs;


}
