package com.dbappsecurity.aas.module.resources.collect;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * API路径信息工具。 API入库模块私有逻辑，解析结果和C端有差异，存在Java端特有的解析逻辑，外界模块不要使用。
 *
 * @author spike.wang
 * @ClassName ApiPathSegmentUtils.java
 * @createTime 2023/5/31 10:31:00
 */
public class ApiPathSegmentUtils {


  private ApiPathSegmentUtils() {
  }


  /**
   * 解析请求URL路径成段信息，仅用于发现段信息为空的情况下补偿。 其他模块不要使用此逻辑，此逻辑与C端逻辑有差异，当URL只有一个斜杠时，C端逻辑为空JSON，此处逻辑为一个元素，便于内部识别
   *
   * @param reqUrl 请求的URL路径，可能带有参数
   *
   * @return java.util.Map<java.lang.String, java.lang.String> 解析出的段信息
   *
   * @author spike.wang
   * @date 2023/5/31 10:34
   */
  public static Map<String, String> parseReqUrlSegmentsWithZeroFix(String reqUrl) {
    if (CharSequenceUtil.isEmpty(reqUrl)) {
      return Collections.emptyMap();
    }
    //取问号或分号之前的，问号或分号作为参数标志
    StringBuilder reqUrlRebuildBuilder = new StringBuilder(reqUrl.length());
    reqUrl.chars()
        .takeWhile(c -> c != '?' && c != ';')
        .forEach(c -> reqUrlRebuildBuilder.append((char) c));
    reqUrl = reqUrlRebuildBuilder.toString();
    if ("/".equals(reqUrl)) {
      //Java端特有逻辑，只有一个斜杠的情况下，解析成第0位空字符串，便于内部匹配
      return Map.of("0", "");
    }
    reqUrl = reqUrl.replaceFirst("^/", "");
    List<String> urlParts = CharSequenceUtil.split(reqUrl, '/', false, false);
    Map<String, String> apiPathSegments = LinkedHashMap.newLinkedHashMap(urlParts.size());
    for (int i = 0; i < urlParts.size(); i++) {
      String urlPart = urlParts.get(i);
      apiPathSegments.put(String.valueOf(i), urlPart);
    }

    return apiPathSegments;
  }

  /**
   * 判断API段信息是否合法。目前只判断key是否为从0开始不间断递增
   *
   * @param apiPathSegments API段信息
   *
   * @return boolean true - API段信息合法，false - API段信息不合法
   *
   * @author spike.wang
   * @date 2024/3/13 11:45
   */
  public static boolean isValidPathSegments(Map<String, String> apiPathSegments) {
    int segmentSize = apiPathSegments.size();

    return IntStream.range(0, segmentSize)
        .mapToObj(Integer::toString)
        .noneMatch(segmentKey -> apiPathSegments.get(segmentKey) == null);
  }

  /**
   * 基于API段信息重建路径。重建之后可去掉路径中的查询参数
   *
   * @param apiPathSegments API段信息
   *
   * @return java.lang.String 重组之后的路径
   *
   * @author spike.wang
   * @date 2024/3/13 11:47
   */
  public static String rebuildPathFromSegments(Map<String, String> apiPathSegments) {
    return apiPathSegments.entrySet()
        .stream()
        .filter(entry -> NumberUtil.isInteger(entry.getKey()))
        .sorted(Comparator.comparingInt(entry -> Integer.parseInt(entry.getKey())))
        .map(Entry::getValue)
        //排除PG中无法入库的特殊字符
        .map(s -> s.replace("\u0000", "").replace("\0", "").replace("0x00", "").replace("0x", ""))
        .collect(Collectors.joining("/", "/", ""));
  }
}
