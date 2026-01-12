package com.dbappsecurity.aas.module.resources.collect.common;

import cn.hutool.core.util.RandomUtil;
import com.github.benmanes.caffeine.cache.Expiry;
import java.time.Duration;

/**
 * 缓存过期时间随机化控制器
 *
 * @author spike.wang
 * @ClassName CacheRandomExpiry.java
 * @createTime 2024/4/1 17:31:00
 */
public class CacheRandomExpiry<K, V> implements Expiry<K, V> {

  /**
   * 创建之后最大保留时间最大值
   */
  private long expireAfterCreateMaxTime = 0L;

  /**
   * 更新之后最大保留时间最大值
   */
  private long expireAfterUpdateMaxTime = 0L;

  /**
   * 读取之后最大保留时间最大值
   */
  private long expireAfterReadMaxTime = 0L;

  /**
   * 设置创建之后最大保留时间最大值
   *
   * @param expireAfterCreateMaxTime 创建之后最大保留时间最大值
   *
   * @return com.dbappsecurity.aas.utils.CacheRandomExpiry<K, V> 当前对象自身，用于链式调用
   *
   * @author spike.wang
   * @date 2024/4/1 19:28
   */
  public CacheRandomExpiry<K, V> setExpireAfterCreateMaxTime(Duration expireAfterCreateMaxTime) {
    this.expireAfterCreateMaxTime = expireAfterCreateMaxTime.toNanos();

    return this;
  }

  /**
   * 设置更新之后最大保留时间最大值
   *
   * @param expireAfterUpdateMaxTime 更新之后最大保留时间最大值
   *
   * @return com.dbappsecurity.aas.utils.CacheRandomExpiry<K, V> 当前对象自身，用于链式调用
   *
   * @author spike.wang
   * @date 2024/4/1 19:32
   */
  public CacheRandomExpiry<K, V> setExpireAfterUpdateMaxTime(Duration expireAfterUpdateMaxTime) {
    this.expireAfterUpdateMaxTime = expireAfterUpdateMaxTime.toNanos();

    return this;
  }

  /**
   * 设置读取之后最大保留时间最大值
   *
   * @param expireAfterReadMaxTime 读取之后最大保留时间最大值
   *
   * @return com.dbappsecurity.aas.utils.CacheRandomExpiry<K, V> 当前对象自身，用于链式调用
   *
   * @author spike.wang
   * @date 2024/4/1 19:28
   */
  public CacheRandomExpiry<K, V> setExpireAfterReadMaxTime(Duration expireAfterReadMaxTime) {
    this.expireAfterReadMaxTime = expireAfterReadMaxTime.toNanos();

    return this;
  }

  @Override
  public long expireAfterCreate(K key, V value, long currentTime) {
    return this.getRandomNanoOrDefault(this.expireAfterCreateMaxTime);
  }

  @Override
  public long expireAfterUpdate(K key, V value, long currentTime, long currentDuration) {
    return this.getRandomNanoOrDefault(this.expireAfterUpdateMaxTime);
  }

  @Override
  public long expireAfterRead(K key, V value, long currentTime, long currentDuration) {
    return this.getRandomNanoOrDefault(this.expireAfterReadMaxTime);
  }

  /**
   * 生成随机的过期时间（纳秒）或使用默认值
   *
   * @param maxDuration 外界控制的最大过期时间，为空的情况下则使用默认值，即永不过期
   *
   * @return long 随机出来的过期时间（纳秒），如果没有控制则返回默认值即永不过期
   *
   * @author spike.wang
   * @date 2024/4/1 19:30
   */
  private long getRandomNanoOrDefault(long maxDuration) {
    if (maxDuration <= 0L) {
      return Long.MAX_VALUE;
    }

    //在最大过期时间的后半段期间随机过期。排除前半段是因为避免缓存效果太短，后半段随机是避免缓存雪崩
    return RandomUtil.randomLong(maxDuration / 2, maxDuration);
  }

}
