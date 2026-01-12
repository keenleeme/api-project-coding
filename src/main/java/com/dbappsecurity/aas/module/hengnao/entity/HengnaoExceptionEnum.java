package com.dbappsecurity.aas.module.hengnao.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 恒脑异常枚举类
 *
 * @author zhen.li
 * @ClassName HengnaoExceptionEnum.java
 * @createTime 2025/3/28 11:04:00
 */
@Getter
@AllArgsConstructor
public enum HengnaoExceptionEnum {

  API_CALL_TIMEOUT("apiCallTimeout", "恒脑接口调用超时"),
  ACQUIRE_SEMAPHORE_TIMEOUT("acquireSemaphoreTimeout", "恒脑接口调用失败");

  private final String code;

  private final String desc;

  @Override
  public String toString() {
    return this.desc;
  }
}
