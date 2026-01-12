package com.dbappsecurity.aas.utils;

import java.util.Collection;
import java.util.concurrent.Future;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Future相关工具类
 *
 * @author spike.wang
 * @ClassName FutureUtil.java
 * @createTime 2022/7/13 10:40:00
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FutureUtil {


  /**
   * 等待所有的future结束，忽略返回值，吞掉任何异常，不往外抛
   *
   * @param futures 需要等待的future列表
   *
   * @author spike.wang
   * @date 2022/7/13 14:01
   */
  public static void waitQuietly(Collection<? extends Future<?>> futures) {
    for (Future<?> future : futures) {
      try {
        future.get();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("等待future返回时被中断", e);
      } catch (Exception e) {
        log.warn("等待future返回时异常，已忽略", e);
      }
    }
  }

}
