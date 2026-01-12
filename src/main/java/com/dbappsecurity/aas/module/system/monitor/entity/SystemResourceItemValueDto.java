package com.dbappsecurity.aas.module.system.monitor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
   * 系统监控-监控值-前端返回
   *
   * @author ning.liu
   * @date 2022/7/29 10:02
   */
  @Data
  @Accessors(chain = true)
  @EqualsAndHashCode(callSuper = false)
  @ToString(callSuper = true)
  public class SystemResourceItemValueDto implements Serializable {
    /**
     * 时间（x轴）
     */
    Long systemResourceHistoryClock;
    /**
     * 数值Max（y轴）
     */
    String systemResourceHistoryValueMax;
    /**
     * 数值Avg（y轴）
     */
    String systemResourceHistoryValueAvg;
  }