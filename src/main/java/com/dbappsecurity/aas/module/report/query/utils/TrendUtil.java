package com.dbappsecurity.aas.module.report.query.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateModifier;
import cn.hutool.core.date.DateModifier.ModifyType;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * 趋势类数据处理工具类
 *
 * @author stream.shen
 * @ClassName TrendUtil.java
 * @createTime 2022/6/23 10:35:00
 */
@Slf4j
public class TrendUtil {

  /**
   * 时间趋势正则表达式
   *
   * <br>注意当前工具类的最小时间单位为s
   */
  private static final String TIME_PATTERN_STRING = "^([0-9]*)([shdwmy]|min)$";

  /**
   * 时间趋势正则对象
   */
  private static final Pattern TIME_PATTERN = Pattern.compile(TIME_PATTERN_STRING, Pattern.CASE_INSENSITIVE);

  /**
   * 数字+单位的正则表达式
   */
  private static final Pattern NUM_UNIT_PATTERN = Pattern.compile("([0-9]*)(.+)", Pattern.CASE_INSENSITIVE);

  /**
   * 用于保存遍历顺序的key集合
   */
  private static final List<String> INTERVAL_FOREACH_LIST = CollectionUtil.newArrayList("y", "m", "w", "d", "h", "min",
      "s");

  private static final Map<String, TemporalUnit> TIME_UNIT_MAPPING = Map.of("s", ChronoUnit.SECONDS, "min",
      ChronoUnit.MINUTES, "h", ChronoUnit.HOURS, "d", ChronoUnit.DAYS, "w", ChronoUnit.WEEKS, "m", ChronoUnit.MONTHS,
      "y", ChronoUnit.YEARS);

  private static final Map<String, Integer> TIME_UNIT_DATE_FIELD_MAPPING = Map.of("s", Calendar.SECOND, "min",
      Calendar.MINUTE, "h", Calendar.HOUR_OF_DAY, "d", Calendar.DAY_OF_MONTH, "w", Calendar.WEEK_OF_YEAR, "m",
      Calendar.MONTH, "y", Calendar.YEAR);

  /**
   * 把数据查询的原始趋势结果列表进行聚合,分成时间点
   *
   * <br>当前方法要求basicRecordList是时间递增的有序集合
   *
   * @param startTime       查询条件的开始时间(Unix毫秒)
   * @param endTime         查询条件的结束时间(Unix毫秒)
   * @param interval        聚合的时间粒度,可以是h、d、w、m、y分别对应的是小时、天、周、月、年,可以在单位前面加数字表示倍数,如4h表示4 小时
   * @param basicRecordList 数据库查出的趋势数据集合
   * @param objBuilder      集合元素构造器
   * @param getTimeFunc     获取时间点
   * @param getValFunc      获取值值
   *
   * @return java.util.List<T> 按时间粒度做了聚合的,并且按时间升序排序的结果列表
   *
   * @author stream.shen
   * @date 2022/6/24 13:43
   */
  public static <T> List<T> buildTrend(long startTime, long endTime, String interval, List<T> basicRecordList,
      BiFunction<Long, Long, T> objBuilder, Function<T, Long> getTimeFunc, Function<T, Long> getValFunc) {
    List<T> groupedList = new ArrayList<>();
    //集合遍历指针标识
    int recordPointer = 0;
    //当前时间片终点
    long thisPeriodLimit;
    for (long time = startTime; time < endTime; time = thisPeriodLimit) {
      //当前时间区间内的总值
      long val = 0L;
      //当前时间区间的秒上限
      thisPeriodLimit = getNextTimePoint(time, interval);
      //从指针位置开始,遍历原始结果集(原始结果集只进行一次遍历，因此必须要求是时间递增有序的)
      for (int recordIndex = recordPointer; recordIndex < basicRecordList.size(); ++recordIndex) {
        T basicStatistic = basicRecordList.get(recordIndex);
        if (basicStatistic == null) {
          continue;
        }
        //此条原始结果集的记录时间
        long basicRecordTime = getTimeFunc.apply(basicStatistic);
        if (basicRecordTime < thisPeriodLimit) {
          //此条原始结果在当前时间区间范围内,记录下值
          val += getValFunc.apply(basicStatistic) == null ? 0 : getValFunc.apply(basicStatistic);
          //记录指针,指针永远指向未被记录的那一条
          ++recordPointer;
        } else {
          //此条原始结果集不在当前时间区间范围内,跳出遍历
          break;
        }
      }
      //构建当前时间区间的统计结果
      T statistics = objBuilder.apply(time, val);
      //记录下统计结果
      groupedList.add(statistics);
    }

    return groupedList;
  }

  public static <T> List<T> buildTrend(String interval, List<T> basicRecordList, BiFunction<Long, Long, T> objBuilder,
      Function<T, Long> getTimeFunc, Function<T, Long> getValFunc) {
    if (CollectionUtil.isEmpty(basicRecordList)) {
      return basicRecordList;
    }
    Long startTime = getTimeFunc.apply(basicRecordList.get(0));
    Long endTime = getTimeFunc.apply(basicRecordList.get(basicRecordList.size() - 1));
    return buildTrend(startTime, endTime, interval, basicRecordList, objBuilder, getTimeFunc, getValFunc);
  }

  /**
   * 获取时间粒度的下一个时间点,强行按时间单位对齐, 比如时间单位是月,则强行按照每月1号0点对齐
   *
   * @param nowTimeSecond 循环过程中的当前走到的时间点(Unix秒级别时间戳)
   * @param interval      时间粒度
   *
   * @return long 下一个时间点(Unix秒级别时间戳)
   *
   * @author stream.shen
   * @date 2022/6/24 9:40
   */
  public static long getNextTimePoint(long nowTimeSecond, String interval) {
    Matcher matcher = NUM_UNIT_PATTERN.matcher(interval);
    if (!matcher.matches()) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TREND_UTIL_INTERVAL_EXCEPTION, "1", interval);
    }
    String valStr = matcher.group(1);
    int val = NumberUtils.toInt(valStr, 1);
    String key = matcher.group(2);
    //当时间倍数小于0时,不允许继续执行
    if (val <= 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TREND_UTIL_INTERVAL_EXCEPTION, "3", interval);
    }
    //根据时间粒度获取要对齐的时间字段
    Integer dateField = TIME_UNIT_DATE_FIELD_MAPPING.get(key);
    if (dateField == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TREND_UTIL_INTERVAL_EXCEPTION, "4", interval);
    }
    DateTime nowDateTime = new DateTime(nowTimeSecond * 1000, TimeZone.getDefault());
    Calendar nowCalendar = nowDateTime.toCalendar();
    //把此日期的对应字段后面的所有数强行归零,比如当前时间为2019-12-03 10:53:56,要重置的字段为h,则重置后的时间为2019-12-03 10:00:00
    nowCalendar = DateModifier.modify(nowCalendar, dateField, ModifyType.TRUNCATE);
    //把对应的日期字段+val,作为下一个时间点
    nowCalendar.add(dateField, val);
    //返回下一个时间点的秒数
    return nowCalendar.getTimeInMillis() / 1000L;
  }

  /**
   * 根据时间插值和等分数量返回合适的时间间隔标识
   *
   * <br>返回的间隔时间时间上并不一定准确的将时间范围切割为准确的partitions
   *
   * @param timeMsDifference 时间差(Unix秒)
   * @param partitions       分割数量
   *
   * @return java.lang.String 建议时间间隔标识 默认情况下为3d 标识间隔3天为一个区间
   *
   * @author stream.shen
   * @date 2022/6/24 13:55
   */
  public static String getRecommendedInterval(long timeMsDifference, int partitions) {
    long step = timeMsDifference / partitions;
    for (String s : INTERVAL_FOREACH_LIST) {
      TemporalUnit unit = TIME_UNIT_MAPPING.get(s);
      if (unit == null) {
        //虽然不可能获取不到
        throw new IllegalArgumentException(s + "为非法key，在TIME_UNIT_MAPPING中查询不到对应数据");
      } else {
        long unitSeconds = unit.getDuration().get(ChronoUnit.SECONDS);
        long n = Math.round(1.0 * step / unitSeconds);
        if (n > 0) {
          return n + s;
        }
      }
    }
    return "3d";
  }

  /**
   * 将任意集合转化为任意集合
   *
   * @param t               待转换的集合
   * @param getTimeFunc     获取时间
   * @param getValFunc      获取数量
   * @param sObjBuilderFunc 期望转换的对象构建器
   * @param setTimeFunc     设置时间
   * @param setValFunc      设置数量
   *
   * @return java.util.List<T>
   *
   * @author stream.shen
   * @date 2022/6/26 9:47
   */
  public static <E, T> List<E> convert(List<T> t, Function<T, Long> getTimeFunc, Function<T, Long> getValFunc,
      Supplier<E> sObjBuilderFunc, BiConsumer<E, Long> setTimeFunc, BiConsumer<E, Long> setValFunc) {
    return t.stream().map(el -> {
      E e = sObjBuilderFunc.get();
      setTimeFunc.accept(e, getTimeFunc.apply(el));
      setValFunc.accept(e, getValFunc.apply(el));
      return e;
    }).collect(Collectors.toList());
  }

  /**
   * 生成趋势图的统计间隔标识
   * <br>
   * 五天以内都为h 四个月以内都为d 四个月以上都为m
   *
   * @param differenceSecond	时间间隔差值(秒)
   * @return java.lang.String
   * @throws
   * @author stream.shen
   * @date 2022/12/27 20:14
  */
  public static String getTimeInterval(Long differenceSecond){
    long n = differenceSecond / ChronoUnit.MONTHS.getDuration().getSeconds();
    if (n >= 4) {
      return "m";
    }
    n = differenceSecond / ChronoUnit.DAYS.getDuration().getSeconds();
    if(n>=5){
      return "d";
    }
    n = differenceSecond / ChronoUnit.HOURS.getDuration().getSeconds();
    if(n>=5){
      return "h";
    }
    return "min";
  }

  public static String getDayInterval(Long differenceSecond) {
    long n = differenceSecond / ChronoUnit.DAYS.getDuration().getSeconds();
    if (n <= 7) {
      return "d";
    }
    n = differenceSecond / ChronoUnit.MONTHS.getDuration().getSeconds();
    if (n > 1){
      return "m";
    }
    return "d";
  }

  public static String getDayIntervalSql(String interval) {
    if ("m".equals(interval)) {
      return "1 months";
    }
    return "1 days";
  }

  public static String getTimeFormatSql(String interval) {
    if ("m".equals(interval)) {
      return "YYYY-mm";
    }
    return "YYYY-mm-dd";
  }

  public static String generateIntervalXUnit(String interval) {
    String sqlTemplate = "INTERVAL {} {}";
    int x = 1;
    String unit = "DAY";

    Matcher matcher = Pattern.compile("^([0-9]*)([shdwmy]|min)$", Pattern.CASE_INSENSITIVE).matcher(interval);

    if (!matcher.matches()) {
      log.error("根据interval生成interval x unit 格式sql失败，入参interval{}不合法",interval);
    } else {
      x = NumberUtils.toInt(matcher.group(1), 1);
      String group2 = matcher.group(2);
      switch (group2){
        case "s": unit = "SECOND";break;
        case "min": unit = "MINUTE";break;
        case "h": unit = "HOUR";break;
        case "d": unit = "DAY";break;
        case "m": unit = "MONTH";break;
        default:log.error("Unit 提取失败，默认单位为DAY");
      }
    }
    return CharSequenceUtil.format(sqlTemplate, x, unit);
  }

  /**
   * 生成最近一个月的日期集合
   *
   * @return java.util.List<java.lang.String>
   * @author zhen.li
   * @date 2023/2/6 14:02
  */
  public static List<String> buildLatestMonthDateList() {
    DateTimeFormatter pattern = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    List<String> dateRangeList = new ArrayList<>();
    // 结束日期
    LocalDate endDate = LocalDate.now();
    // 开始日期
    LocalDate startDate = endDate.minusMonths(1L);
    while (startDate.compareTo(endDate) < 1) {
      dateRangeList.add(startDate.format(pattern));
      startDate = startDate.plusDays(1L);
    }
    return dateRangeList;
  }

}















