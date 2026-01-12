package com.dbappsecurity.aas.module.system.tcpdump.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * tcpdump任务状态枚举
 *
 * @author yunke.cao
 * @ClassName TcpDumpTaskStatus.java
 * @createTime 2025/9/24 14:17:00
 */
@Getter
@AllArgsConstructor
public enum TcpDumpTaskStatus {

  WAITING(0, "等待中"),
  RUNNING(1, "进行中"),
  COMPLETED(2, "完成"),
  FAILED(3, "失败"),
  STOPPED(4, "已停止");

  private final int code;
  private final String desc;
  private final static Map<Integer, TcpDumpTaskStatus> code2Status = Arrays.stream(TcpDumpTaskStatus.values())
          .collect(Collectors.toMap(TcpDumpTaskStatus::getCode, Function.identity()));

  public static TcpDumpTaskStatus of(int code) {
    return code2Status.get(code);
  }
}
