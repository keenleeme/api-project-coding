package com.dbappsecurity.aas.utils;

import java.time.Duration;

/**
 * @Classname :  LogSpeedUtil
 * @Description : 计算日志速度
 * @Date :2023/7/28 15:47
 * @Created by   : lion.li
 */
public class LogSpeedUtil {
  /**
   * 根据数量和时间范围计算速度
   *
   * @param count    处理数量
   * @param duration 处理时间范围
   * @return java.lang.String 速度字符串，格式化到小数点后两位
   * @author spike.wang
   */
  public static String calculateSpeed(long count, Duration duration) {
    //判断大小
    if (duration.isZero()) {
      return "0";
    }
    long secondsPart = duration.toSeconds();
    int msPart = duration.toMillisPart();
    //速度打印不需要很高的精度，快速计算即可
    double fullTime = secondsPart + msPart / 1000d;
    //计算平均每秒的速度，速度打印不需要很高的精度，快速计算即可
    double countPerMs = count / fullTime;

    return String.format("%.2f", countPerMs);
  }

}
