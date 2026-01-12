package com.dbappsecurity.aas.utils;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import java.io.File;
import java.text.DecimalFormat;

/**
 * 日期格式化工具
 *
 * @author zhen.li
 * @ClassName DateFormatUtil.java
 * @createTime 2025/9/19 10:05
 */
public class DataMaintenanceUtil {

  private static final String[] UNITS = new String[]{"B", "KB", "MB", "GB", "TB"};

  private DataMaintenanceUtil() {
  }

  /**
   * 将byte转成K
   *
   * @param size 字节大小
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2025/9/19 10:05
   */
  public static String byte2unit(long size) {
    if (0 == size) {
      return "0B";
    }
    int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
    return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + UNITS[digitGroups];
  }

  /**
   * 去除日期字符串中的"-"
   *
   * @param srcStr 原串
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2025/9/19 10:05
   */
  public static String dateConversionFormat(String srcStr, String split) {
    return srcStr.replace("-", split);
  }

  /**
   * 计算文件或者目录大小
   *
   * @param file 文件或目录
   *
   * @return long 大小
   *
   * @author zhen.li
   * @date 2025/9/19 10:05
   */
  public static long size(File file) {
    Assert.notNull(file, "file argument is null !");
    if (!file.exists()) {
      return 0L;
    }

    if (file.isDirectory()) {
      long size = 0L;
      File[] subFiles = file.listFiles();
      if (ArrayUtil.isEmpty(subFiles)) {
        return 0L;
      }

      for (File subFile : subFiles) {
        size += size(subFile);
      }
      return size;
    } else {
      return file.length();
    }
  }
}
