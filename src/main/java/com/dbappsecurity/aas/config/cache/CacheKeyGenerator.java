package com.dbappsecurity.aas.config.cache;

import java.lang.reflect.Method;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.interceptor.KeyGenerator;

/**
 * Spring Cache 缓存的 key 生成器，根据被代理的方法信息生成缓存key
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName CacheKeyGenerator.java
 * @Description Spring Cache 缓存的 key 生成器，根据被代理的方法信息生成缓存key
 * @createTime 2020/4/21 13:50:00
 */
@Slf4j
public class CacheKeyGenerator implements KeyGenerator {

  /**
   * 根据被配置缓存的方法的信息生成缓存的key，生成出来的key为：类名@方法名:入参列表的字符串表示形式
   *
   * @param target 被缓存注解代理的实体类
   * @param method 被缓存注解标注的方法
   * @param params 此方法的入参列表
   *
   * @return java.lang.Object 生成出来的缓存key
   *
   * @author spike.wang
   * @date 2020/4/21 14:59
   */
  @Override
  public Object generate(Object target, Method method, Object... params) {
    StringBuilder keyBuilder = new StringBuilder();
    keyBuilder.append(target.getClass().getName())
        .append("@")
        .append(method.getName())
        .append(":");
    // 把入参列表转为字符串的表示形式。
    // 这里不直接针对入参数组进行Arrays.deepToString，仅当在入参中发现某个参数是数组时才对此参数使用Arrays.deepToString，
    // 因为Arrays.deepToString会创建出至少一个StringBuilder对象和至少一个HashSet对象且发生了对象逃逸，造成内存浪费，
    // 而需要缓存的方法的入参绝大部分都是基本类型或字符串，因此这里尽量拼接简单的toString()
    for (Object param : params) {
      if (param == null) {
        keyBuilder.append("null");
      } else if (param.getClass().isArray()) {
        keyBuilder.append(Arrays.deepToString((Object[]) param));
      } else {
        keyBuilder.append(param.toString());
      }
      keyBuilder.append(",");
    }

    return keyBuilder.toString();
  }
}
