package com.dbappsecurity.aas.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 高性能64位字符串哈希算法 - Java版本
 * 基于xxHash64算法，与C版本保持一致
 * 专门用于dip+dport+域名格式的字符串哈希
 * 支持千万级别数据量，碰撞概率极低
 */
public class StringHash64Util {

  private static final Logger log = LoggerFactory.getLogger(StringHash64Util.class);

  static {
    log.info(">>> >>> >>> 加载高性能hash64算法动态链接库开始 <<< <<< <<<");
    System.load("/aas/backend/pub_lib/libaas_hash64_2.so");
    log.info(">>> >>> >>> 加载高性能hash64算法动态链接库成功 <<< <<< <<<");
  }

  public static native long stringToHash64(String str);

}