package com.dbappsecurity.aas.module.system.tcpdump.service;

import com.dbappsecurity.aas.utils.CmdUtil;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author DemonJun
 * @version 1.0.0
 * @ClassName ShellService.java
 * @Description
 * @createTime 2019-06-24 15:48:00
 */
@Service
@Slf4j
public class ShellService {

  /**
   * 异步执行shell命令
   *
   * @param filePath 工作目录
   * @param cmdList  shell命令集合
   *
   * @author DemonJun
   * @date 2019-06-24 15:49
   */
  @Async
  public void executeShellAsync(File filePath, List<String[]> cmdList) {
    for (String[] cmd : cmdList) {
      try {
        CmdUtil.executeShell(filePath, cmd);
      } catch (Exception e) {
        log.warn("{} - execute error - {}", Arrays.toString(cmd), e.getMessage());
      }
    }
  }

  /**
   * 同步执行shell命令
   *
   * @param filePath 工作目录
   * @param cmd      shell命令集合
   *
   * @author DemonJun
   * @date 2019-06-24 15:49
   */
  public String executeShellSync(File filePath, String[] cmd) {
    return CmdUtil.executeShell(filePath, cmd);
  }
}
