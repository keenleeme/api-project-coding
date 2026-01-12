package com.dbappsecurity.aas.module.report.query.utils;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 报表数据处理工具类
 *
 * @author zhen.li
 * @ClassName ReportDataUtil.java
 * @createTime 2023/4/20 11:50:00
 */
public class ReportDataUtil {

  /**
   * 根据分段数获取时间分段数
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   * @param segments  分段数
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/4/20 19:29
   */
  private static Long getDateTimeSegmentsNum(Long startTime, Long endTime, int segments) {
    long millsDif = endTime - startTime;
    long segmentMills = 24 * 60 * 60 * 1000L / segments;
    long segmentNums = millsDif / segmentMills;
    if (millsDif % segmentMills != 0) {
      segmentNums++;
    }
    return segmentNums;
  }

  /**
   * 获取时间范围
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO>
   *
   * @author zhen.li
   * @date 2023/4/20 19:30
   */
  public static List<ReportQueryDTO> getTimeRange(Long startTime, Long endTime) {
    List<ReportQueryDTO> dtoList = new ArrayList<>();
    long millsDif = endTime - startTime;
    long oneDayMills = 24 * 60 * 60 * 1000L;
    long dayNum = millsDif / oneDayMills;
    if (millsDif % oneDayMills != 0) {
      dayNum++;
    }
    for (long i = 0; i < dayNum; i++) {
      ReportQueryDTO dto = new ReportQueryDTO();
      dto.setStartTime(startTime + oneDayMills * i);
      if (i == dayNum - 1) {
        dto.setEndTime(endTime);
      } else {
        dto.setEndTime(startTime + oneDayMills * (i + 1));
      }
      dtoList.add(dto);
    }
    return dtoList;
  }

  /**
   * 根据分段数获取时间范围
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   * @param segments  分段数
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO>
   *
   * @author zhen.li
   * @date 2023/4/20 19:31
   */
  public static List<ReportQueryDTO> getDateTimeRange(Long startTime, Long endTime, int segments) {
    long segmentMills = 24 * 60 * 60 * 1000L / segments;
    long segmentsNum = getDateTimeSegmentsNum(startTime, endTime, segments);
    List<ReportQueryDTO> dtoList = new ArrayList<>();
    LocalDateTime startDateTime = LocalDateTimeUtil.of(startTime, ZoneId.systemDefault());
    LocalDateTime dateTime = LocalDateTime.of(startDateTime.getYear(), startDateTime.getMonth(),
        startDateTime.getDayOfMonth(), 0, 0);
    for (long i = 0; i < segmentsNum; i++) {
      ReportQueryDTO dto = new ReportQueryDTO();
      long startMills = LocalDateTimeUtil.toEpochMilli(dateTime.plus(i * segmentMills, ChronoUnit.MILLIS));
      dto.setStartTime(startMills);
      if (startMills == endTime) {
        continue;
      }
      if (i == segmentsNum - 1) {
        dto.setEndTime(endTime);
      } else {
        long endMills = LocalDateTimeUtil.toEpochMilli(dateTime.plus((i + 1) * segmentMills, ChronoUnit.MILLIS));
        dto.setEndTime(endMills);
      }
      dtoList.add(dto);
    }
    return dtoList;
  }

  /**
   * 根据分段数获取时间范围
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   * @param segments  分段数
   *
   * @return java.util.Map<java.lang.Long, java.util.List<com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO>>
   *
   * @author zhen.li
   * @date 2023/4/20 19:32
   */
  public static Map<Long, List<ReportQueryDTO>> getDateTimeSegmentsRange(Long startTime, Long endTime, int segments) {
    Map<Long, List<ReportQueryDTO>> segmentsRangeMap = new TreeMap<>();
    List<ReportQueryDTO> dateTimeRange = getDateTimeRange(startTime, endTime, 1);
    for (ReportQueryDTO dto : dateTimeRange) {
      segmentsRangeMap.put(dto.getStartTime(), getDateTimeRange(dto.getStartTime(), dto.getEndTime(), segments));
    }
    return segmentsRangeMap;
  }

  /**
   * 获取前7天的开始和结束时间
   *
   * @return org.apache.commons.lang3.tuple.Pair<java.time.LocalDateTime,java.time.LocalDateTime>
   * @author zhen.li
   * @date 2024/6/6 14:31
   */
  public static Pair<LocalDateTime, LocalDateTime> getStartAndEndTimeForBefore7Days() {
    LocalDateTime yesterdayTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTimeUtil.endOfDay(yesterdayTime);
    LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(yesterdayTime.minusDays(7));
    return Pair.of(startTime, endTime);
  }

  /**
   * 获取前7天的开始和结束时间（Long类型）
   *
   * @return org.apache.commons.lang3.tuple.Pair<java.lang.Long,java.lang.Long>
   * @author zhen.li
   * @date 2024/6/6 16:08
   */
  public static Pair<Long, Long> getStartAndEndTimeLongForBefore7Days() {
    LocalDateTime yesterdayTime = LocalDateTime.now().minusDays(1);
    LocalDateTime endTime = LocalDateTimeUtil.endOfDay(yesterdayTime);
    LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(yesterdayTime.minusDays(7));
    return Pair.of(LocalDateTimeUtil.toEpochMilli(startTime) * 1000L, LocalDateTimeUtil.toEpochMilli(endTime) * 1000L);
  }

}
