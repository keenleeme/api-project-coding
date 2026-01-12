package com.dbappsecurity.aas.module.system.filterRule.util;

import java.util.HashMap;
import java.util.Map;

/**
 * 本地线程工具类
 *
 * @author zhen.li
 * @ClassName ThreadLocalUtil.java
 * @createTime 2023/3/23 16:26:00
 */
public class ThreadLocalUtil {

  private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

  public static void init() {
    Map<String, Object> map = THREAD_LOCAL.get();
    if (map == null) {
      map = new HashMap<>();
      THREAD_LOCAL.set(map);
    }
  }

  public static void put(String key, Object value) {
    init();
    Map<String, Object> map = THREAD_LOCAL.get();
    map.put(key, value);
    THREAD_LOCAL.set(map);
  }

  public static Object get(String key) {
    init();
    Map<String, Object> map = THREAD_LOCAL.get();
    return map.get(key);
  }

  public static void remove() {
    THREAD_LOCAL.remove();
  }

}
