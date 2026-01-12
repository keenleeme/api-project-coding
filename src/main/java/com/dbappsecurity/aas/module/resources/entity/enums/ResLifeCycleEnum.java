package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 生命周期 枚举
 *
 * @author zhen.li
 * @ClassName LifeCycleEnum.java
 * @createTime 2022/11/21 16:58:00
 */
@Getter
@AllArgsConstructor
public enum ResLifeCycleEnum {

  /**
   * 新发现
   */
  NEW("new", "新发现"),
  /**
   * 活跃
   */
  ACTIVE("active", "活跃"),
  /**
   * 复活
   */
  RELIVE("relive", "复活"),
  /**
   * 疑似下线
   */
  OFFLINE("offline", "疑似下线");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

  /**
   * 应用数据再次推送时，为生命周期打标
   * 1、新发现：当前时间 - 发现时间 < 设置的生命周期
   * 2、活跃：不满足新发现 且 当前时间 - 最近活跃时间 < 设置的生命周期
   * 3、疑似下线：不满足活跃 且 当前时间 - 最近活跃时间 > 设置的生命周期
   * 4、复活：当处于疑似下线状态时，当前时间 - 最近活跃时间 < 设置的生命周期
   */
  public static ResLifeCycleEnum getLifeCycle(LocalDateTime discoverTime, LocalDateTime lastActiveTime, LocalDateTime lastReliveTime,
      ResLifeCycleEnum lifeCycle, Integer lifeCycleMarkPeriod) {
    // 当前时间
    LocalDateTime currentDateTime = LocalDateTime.now();
    // 1、判断是否处于复活状态 当前时间 - 活跃时间 < 设置的生命周期 --> 活跃时间 + 生命周期打标天数 > 当前时间
    if (lifeCycle.equals(ResLifeCycleEnum.OFFLINE) && lastActiveTime.plusDays(lifeCycleMarkPeriod)
        .isAfter(currentDateTime)) {
      return ResLifeCycleEnum.RELIVE;
    }
    // 2、判断是否处于活跃状态 当前时间 - 发现时间 > 设置的生命周期 且 当前时间 - 活跃时间 < 设置的生命周期
    if (discoverTime.plusDays(lifeCycleMarkPeriod).isBefore(currentDateTime)
        && lastActiveTime.plusDays(lifeCycleMarkPeriod).isAfter(currentDateTime)) {
      // 当前状态为复活，且当前时间 - 复活时间 > 设置的生命周期 --> 活跃
      if (lifeCycle.equals(ResLifeCycleEnum.RELIVE)) {
        if (lastReliveTime != null && lastReliveTime.plusDays(lifeCycleMarkPeriod).isBefore(currentDateTime)) {
          return ResLifeCycleEnum.ACTIVE;
        } else {
          return ResLifeCycleEnum.RELIVE;
        }
      }
      return ResLifeCycleEnum.ACTIVE;
    }
    // 3、判断是否处于疑似下线状态 当前时间 - 最近活跃时间 > 设置的生命周期
    if (lastActiveTime.plusDays(lifeCycleMarkPeriod).isBefore(currentDateTime)) {
      return ResLifeCycleEnum.OFFLINE;
    }
    return lifeCycle;
  }

  public static ResLifeCycleEnum getLifeCycle(String value){
    switch (value){
      case "new":return ResLifeCycleEnum.NEW;
      case "active":return ResLifeCycleEnum.ACTIVE;
      case "relive":return ResLifeCycleEnum.RELIVE;
      case "offline":return ResLifeCycleEnum.OFFLINE;
      default: return null;
    }
  }

}
