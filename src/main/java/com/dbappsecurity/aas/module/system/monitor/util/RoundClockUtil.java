package com.dbappsecurity.aas.module.system.monitor.util;

import cn.hutool.core.lang.Dict;
import org.springframework.util.Assert;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Classname :  RoundClockUtil
 * @Date :2023/9/18 19:21
 * @Created by   : lion.li
 */
public class RoundClockUtil {

  /**
   * 获取需要忽略的时钟及时间间隔分钟
   *
   * @param startTime startTime
   * @param endTime endTime
   * @return long
   * @author ning.liu
   * @date 2022/8/1 11:08
   */
  public static Dict getRoundClockAndIntervalMinutes(Long startTime, Long endTime) {
    //间隔分钟
    long intervalMinutes = ChronoUnit.MINUTES.between(Instant.ofEpochSecond(startTime), Instant.ofEpochSecond(endTime));
    Assert.isTrue(intervalMinutes >= 0, "结束时间必须在开始时间之后");
    //对齐度量时钟
    long roundClock;
    if (intervalMinutes < 10) {
      roundClock = 15L;
    } else if (intervalMinutes <= 30) {
      roundClock = 30L;
    } else if (intervalMinutes <= 60) {
      roundClock = 60L;
    } else if (intervalMinutes <= 60 * 6) {
      roundClock = 60L * 5;
    } else if (intervalMinutes <= 60 * 12) {
      roundClock = 60L * 10;
    } else if (intervalMinutes <= 60 * 24) {
      roundClock = 60L * 30;
    } else if (intervalMinutes <= 60 * 24 * 3) {
      roundClock = 60L * 60;
    } else if (intervalMinutes <= 60 * 24 * 7) {
      roundClock = 60L * 60 * 2;
    } else if (intervalMinutes <= 60 * 24 * 15) {
      roundClock = 60L * 60 * 6;
    } else if (intervalMinutes <= 60 * 24 * 30) {
      roundClock = 60L * 60 * 12;
    } else {
      roundClock = 60L * 60 * 24;
    }
    return Dict.create().set("roundClock", roundClock).set("intervalMinutes", intervalMinutes);
  }
  /**
   * 生成时间序列
   *
   * @param startTime	开始时间
   * @param endTime	结束时间
   * @return java.util.List<java.lang.Long> 序列
   * @date 2023/10/1 14:44
   */
  public static List<Long> generateTimeSequence(long startTime, long endTime,long roundClock) {
    return Stream.iterate(startTime, e -> e < endTime, pre -> pre + roundClock).collect(Collectors.toList());
  }
  public static void main(String[] args) {
    System.out.println(generateTimeSequence(1696903395,1696903439,15));
  }
}
