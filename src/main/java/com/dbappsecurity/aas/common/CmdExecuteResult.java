package com.dbappsecurity.aas.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 系统命令执行结果
 *
 * @author spike.wang
 * @ClassName CmdExecuteResult.java
 * @createTime 2020/10/29 15:40:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class CmdExecuteResult {

  /**
   * 执行的命令和参数列表
   */
  private String[] cmd;

  /**
   * 命令执行结果输出
   */
  private String result;

  /**
   * 命令退出码
   */
  private int exitCode;

}
