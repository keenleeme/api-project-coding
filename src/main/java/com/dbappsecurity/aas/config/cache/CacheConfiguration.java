package com.dbappsecurity.aas.config.cache;

import cn.hutool.core.io.NioUtil;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.cache.CacheManagerCustomizer;
import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 缓存相关配置类
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName CacheConfiguration.java
 * @createTime 2020/4/21 13:17:00
 */
@Slf4j
@EnableCaching
@Configuration
public class CacheConfiguration implements CachingConfigurer {


  /**
   * 缓存的key生成器
   *
   * @return org.springframework.cache.interceptor.KeyGenerator Spring Cache缓存的key生成器
   *
   * @author spike.wang
   * @date 2020/4/23 15:08
   */
  @Bean
  @Override
  public KeyGenerator keyGenerator() {
    return new CacheKeyGenerator();
  }


  /**
   * 自定义缓存管理器
   *
   * @deprecated 待把相关缓存改成使用Cleaner，不再使用此处的过期回调，让缓存管理器交给Spring默认配置，且让对应的缓存自己管理自己的清理
   *
   * @param cacheProperties 缓存管理的配置属性
   *
   * @return org.springframework.boot.autoconfigure.cache.CacheManagerCustomizer 缓存管理器的自定义修饰器
   *
   * @author spike.wang
   * @date 2020/4/23 15:18
   */
  @Bean
  @Deprecated(forRemoval = true)
  public CacheManagerCustomizer<CaffeineCacheManager> cacheManagerCustomizer(CacheProperties cacheProperties) {
    return cacheManager -> {
      //获取caffeine的配置属性
      CacheProperties.Caffeine caffeineProperties = cacheProperties.getCaffeine();
      //根据caffeine配置属性自动配置caffeine
      Caffeine<Object, Object> caffeine;
      if (caffeineProperties != null) {
        String spec = caffeineProperties.getSpec();
        caffeine = Caffeine.from(spec);
      } else {
        caffeine = Caffeine.newBuilder();
      }
      //设置caffeine的监听器，在缓存被清除时，自动释放资源
      caffeine.removalListener((k, v, cause) -> {
        if (v instanceof AutoCloseable) {
          NioUtil.close((AutoCloseable) v);
          log.info("已自动关闭被弃用的资源：{}，过期原因：{}", v, cause);
        } else if (v instanceof LazyDestroyHolder) {
          String refHolderString = null;
          if (log.isInfoEnabled()) {
            refHolderString = v.toString();
          }
          ((LazyDestroyHolder<?>) v).destroy();
          log.info("已把资源{}标记为弃用，过期原因：{}", refHolderString, cause);
        }
      });

      cacheManager.setCaffeine(caffeine);
    };
  }


}
