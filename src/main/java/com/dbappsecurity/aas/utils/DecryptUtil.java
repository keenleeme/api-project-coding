package com.dbappsecurity.aas.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import java.io.File;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;

/**
 * 解密规则工具类
 *
 * @author zhen.li
 * @ClassName DecryptUtil.java
 * @createTime 2024/11/14 13:49:00
 */
@Slf4j
public class DecryptUtil {

  private DecryptUtil() {
  }

  /**
   * 解密策略包，解密结果覆盖掉原来的文件。如果解密失败则删除上传的文件。
   *
   * @param ruleFile 上传的文件
   *
   * @throws com.dbappsecurity.aas.exception.ServiceException 策略包解密失败
   * @author spike.wang
   * @date 2023/7/20 22:56
   */
  public static void decryptRulePackage(File ruleFile) {
    String fileAbsolutePath = ruleFile.getAbsolutePath();
    if (!fileAbsolutePath.endsWith(".pkg")) {
      //文件名校验不通过，则不删除文件，防止SSRF场景下删除其他文件（安全检测不通过）
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包文件名格式错误");
    }
    ShellParamCheckUtil.checkParam(fileAbsolutePath, "策略包文件名");
    log.info("开始解密策略包文件{}", fileAbsolutePath);

    Process process = RuntimeUtil.exec("sh", "/aas/srv/sh_script/decrypt_policy_pkg.sh", fileAbsolutePath);

    //进程输出，已经重定向错误流到标准输出流
    String processResult = RuntimeUtil.getResult(process, StandardCharsets.UTF_8);


    //解密脚本退出码
    int processExitValue;
    try {
      processExitValue = process.waitFor();
    } catch (Exception e) {
      log.warn("策略包解密进程等待结束时被中断", e);
      Thread.currentThread().interrupt();
      FileUtil.del(ruleFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包处理时被中断");
    }

    if (processExitValue != 0) {
      //校验失败、文件损坏等
      log.warn("策略包解密失败，进程输出：{}", processResult);
      FileUtil.del(ruleFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包文件解密失败，请检查策略包文件是否损坏");
    }
    log.info("策略包文件{}解密完成", fileAbsolutePath);
  }

}
