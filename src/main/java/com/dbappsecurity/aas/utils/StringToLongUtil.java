package com.dbappsecurity.aas.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;

/**
 * 字符串转Long工具类 将字符串转换为19位无符号Long数字 支持多线程环境，相同字符串产生相同结果
 *
 * @author zhen.li
 * @createTime  2025/9/24
 */
@Slf4j
public class StringToLongUtil {

  private StringToLongUtil() {
    // 工具类，禁止实例化
  }

  /**
   * 缓存已计算的结果，提高性能并确保一致性
   */
  private static final ConcurrentHashMap<String, Long> CACHE = new ConcurrentHashMap<>();

  /**
   * 最大19位无符号Long值  2^63-1
   */
  private static final long MAX_19_DIGIT_UNSIGNED = 9223372036854775807L;

  /**
   * 将字符串转换为19位无符号Long数字
   *
   * @param input 输入字符串，如 "192.168.50.20_50017" 或 "www.baidu.com" 或 "192.168.50.20_50017_test"
   *
   * @return 19位无符号Long数字
   *
   * @throws IllegalArgumentException 如果输入为null或空字符串
   */
  public static long stringToLong(String input) {
    if (input == null || input.trim().isEmpty()) {
      throw new IllegalArgumentException("输入字符串不能为null或空");
    }

    // 先从缓存中查找
    Long cached = CACHE.get(input);
    if (cached != null) {
      return cached;
    }

    // 计算哈希值
    long result = calculateHash(input);

    // 缓存结果
    CACHE.put(input, result);

    log.debug("字符串 '{}' 转换为Long: {}", input, result);
    return result;
  }

  /**
   * 计算字符串的哈希值并转换为19位无符号Long
   *
   * @param input 输入字符串
   *
   * @return 19位无符号Long数字
   */
  private static long calculateHash(String input) {
    try {
      // 使用SHA-256算法计算哈希值
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

      // 将前8个字节转换为long
      long hash = 0;
      for (int i = 0; i < 8; i++) {
        hash = (hash << 8) | (hashBytes[i] & 0xFF);
      }

      // 确保结果为正数（无符号）
      hash = Math.abs(hash);

      // 如果hash为0，使用备用算法
      if (hash == 0) {
        hash = calculateFallbackHash(input);
      }

      // 确保结果在19位范围内
      hash = hash % MAX_19_DIGIT_UNSIGNED;

      // 确保至少是19位数字（在前面补1）
      if (hash < 1000000000000000000L) {
        hash = 1000000000000000000L + (hash % 8999999999999999999L);
      }

      return hash;

    } catch (NoSuchAlgorithmException e) {
      log.error("SHA-256算法不可用，使用备用哈希算法", e);
      return calculateFallbackHash(input);
    }
  }

  /**
   * 备用哈希算法（当SHA-256不可用时使用）
   *
   * @param input 输入字符串
   *
   * @return 19位无符号Long数字
   */
  private static long calculateFallbackHash(String input) {
    long hash = 0;
    long prime = 31;

    for (int i = 0; i < input.length(); i++) {
      hash = hash * prime + input.charAt(i);
      // 防止溢出
      hash = Math.abs(hash) % MAX_19_DIGIT_UNSIGNED;
    }

    // 确保至少是19位数字
    if (hash < 1000000000000000000L) {
      hash = 1000000000000000000L + (hash % 8999999999999999999L);
    }

    return hash;
  }

  /**
   * 清空缓存（用于测试或内存管理）
   */
  public static void clearCache() {
    CACHE.clear();
    log.info("StringToLongUtil缓存已清空");
  }

  /**
   * 获取当前缓存大小
   *
   * @return 缓存中的条目数量
   */
  public static int getCacheSize() {
    return CACHE.size();
  }

  /**
   * 批量转换字符串数组
   *
   * @param inputs 输入字符串数组
   *
   * @return 对应的Long数组
   */
  public static long[] stringArrayToLongArray(String[] inputs) {
    if (inputs == null) {
      return new long[0];
    }

    long[] results = new long[inputs.length];
    for (int i = 0; i < inputs.length; i++) {
      results[i] = stringToLong(inputs[i]);
    }
    return results;
  }
}