package com.dbappsecurity.aas.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.LineHandler;
import com.dbappsecurity.aas.common.CmdExecuteResult;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * 系统命令执行工具
 *
 * @author spike.wang
 * @createTime 2020-10-29 15:31
 */
@Slf4j
public class CmdUtil {


  /**
   * 执行命令
   *
   * @param cmd 命令和参数列表
   *
   * @return java.lang.String 命令执行结果
   *
   * @author spike.wang
   * @date 2020/10/29 15:31
   */
  public static String execute(String... cmd) throws ServiceException {
    return execute(false, cmd);
  }

  /**
   * 执行系统命令，并且设置是否校验命令退出码
   *
   * @param checkExitCode 是否校验命令退出码，为true时，如果命令退出码不是0，则抛出ServiceException
   * @param cmd           命令及参数列表
   *
   * @return java.lang.String 命令执行结果输出
   *
   * @author spike.wang
   * @date 2020/10/29 15:33
   */
  public static String execute(boolean checkExitCode, String... cmd) throws ServiceException {
    return executeShell(null, null, checkExitCode, cmd);
  }

  /**
   * 使用特定环境变量 执行系统命令
   *
   * @param env 环境变量
   * @param cmd 命令和参数列表
   *
   * @return java.lang.String
   *
   * @author wenyu.guo
   * @date 2025/2/28 9:40
   */
  public static String execute(Map<String, String> env, String... cmd) throws ServiceException {
    return executeShell(null, env, false, cmd);
  }

  /**
   * 在特定目录下执行系统命令
   *
   * @param filePath 命令上下文路径
   * @param cmd      命令和参数列表
   *
   * @return java.lang.String 命令执行结果
   *
   * @author spike.wang
   * @date 2020/10/29 15:36
   */
  public static String executeShell(File filePath, String... cmd) throws ServiceException {
    return executeShell(filePath, null, false, cmd);
  }

  /**
   * 在特定目录下，使用特定环境变量 执行系统命令
   *
   * @param filePath 命令上下文路径
   * @param env      环境变量
   * @param cmd      命令和参数列表
   *
   * @return java.lang.String
   *
   * @author wenyu.guo
   * @date 2025/2/27 20:05
   */
  public static String executeShell(File filePath, Map<String, String> env, String... cmd) throws ServiceException {
    return executeShell(filePath, env, false, cmd);
  }

  /**
   * 在特定目录下执行系统命令，并且设置是否校验命令退出码
   *
   * @param filePath      命令执行上下文
   * @param checkExitCode 是否校验命令退出码，如果设为true，则命令退出码不为0时，则抛出ServiceException
   * @param cmd           命令和参数列表
   *
   * @return java.lang.String 命令执行结果输出
   *
   * @throws ServiceException 命令执行失败
   * @author spike.wang
   * @date 2020/10/29 15:38
   */
  public static String executeShell(File filePath, Map<String, String> env, boolean checkExitCode, String... cmd)
      throws ServiceException {
    CmdExecuteResult cmdExecuteResult = executeShellForResult(filePath, env, cmd);
    if (checkExitCode && cmdExecuteResult.getExitCode() != 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CMD_EXECUTE_FAIL_EXCEPTION);
    }

    return cmdExecuteResult.getResult();
  }

  /**
   * 执行系统命令，获取命令执行结果和退出码
   *
   * @param filePath 命令执行上下文路径
   * @param env      环境变量
   * @param cmd      命令和参数列表
   *
   * @return com.dbappsecurity.utils.entity.CmdExecuteResult 命令执行结果
   *
   * @author spike.wang
   * @date 2020/10/29 15:50
   */
  public static CmdExecuteResult executeShellForResult(File filePath, Map<String, String> env, String... cmd) {
    //开始构建子进程
    ProcessBuilder processBuilder = new ProcessBuilder(cmd);
    //命令执行的上下文路径
    processBuilder.directory(filePath);
    //环境变量
    if (CollUtil.isNotEmpty(env)) {
      processBuilder.environment().putAll(env);
    }
    if (log.isDebugEnabled()) {
      log.debug("execute cmd - {}", Arrays.toString(cmd));
    }
    //开启子进程，执行命令
    Process process;
    try {
      process = processBuilder.start();
    } catch (IOException e) {
      log.warn("cmd {} execute get error {}", Arrays.toString(cmd), e.getMessage());
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CMD_EXECUTE_FAIL_EXCEPTION);
    }

    //获取命令输出结果
    String commandOutput;
    try (InputStream processInputStream = process.getInputStream()) {
      StringBuilder outputBuilder = new StringBuilder();
      //把命令输出的每一行都加入StringBuilder中，目的是去掉所有的换行符，和以前的工具行为保持一致
      IoUtil.readUtf8Lines(processInputStream, (LineHandler) outputBuilder::append);
      commandOutput = outputBuilder.toString();
    } catch (IOException e) {
      log.warn("cmd {} execute get error {}", Arrays.toString(cmd), e.getMessage());
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CMD_EXECUTE_FAIL_EXCEPTION);
    } finally {
      process.destroyForcibly();
    }

    //等待进程结束
    try {
      process.waitFor();
      if (log.isDebugEnabled()) {
        log.debug("execute cmd - {} success", Arrays.toString(cmd));
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } finally {
      process.destroyForcibly();
    }

    //构建返回对象
    return new CmdExecuteResult(cmd, commandOutput, process.exitValue());
  }


}
