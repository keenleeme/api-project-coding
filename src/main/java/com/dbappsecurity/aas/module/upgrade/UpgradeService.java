package com.dbappsecurity.aas.module.upgrade;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UpgradeConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 应用升级服务
 *
 * @author spike.wang
 * @ClassName UpgradeService.java
 * @createTime 2022/9/24 10:31:00
 */
@Slf4j
@Service
public class UpgradeService {


  private final UpgradeConfig upgradeConfig;


  public UpgradeService(AppConfig appConfig) {
    this.upgradeConfig = appConfig.getUpgrade();
  }


  /**
   * 应用升级。把升级包移动到升级目录，调用升级脚本，执行升级。
   *
   * 此方法加入synchronized可以用最简单的方式保证不会有多个升级包同时进入方法。 升级脚本在后台运行，此方法使用systemd-run开启子进程，子进程里跑升级脚本。
   * 升级脚本自身有防止多个进程同时跑的机制，所以即使在此方法结束之后立即上传第二个升级包，也会被升级脚本自身忽略。 此方法不能在内存中放置标识来阻挡第二个升级包运行，因为升级逻辑在后台执行，Java程序不知道是否升级成功。
   * 此方法也不能通过遍历进程列表过滤升级脚本名称来判断升级脚本是否在运行，因为准确度不高，哪怕用vim编辑升级脚本，也会认为升级脚本正在运行。
   *
   * @param fileUploadDTO 文件上传DTO，包含了文件上传之后的绝对路径
   *
   * @return com.dbappsecurity.aas.module.upgrade.UpgradeTask 升级任务。目前没有内容，将来再加
   *
   * @author spike.wang
   * @date 2022/9/24 15:13
   */
  public synchronized UpgradeTask upgrade(FileUploadDTO fileUploadDTO) {
    String uploadFilePath = fileUploadDTO.getUploadFilePath();
    log.info("收到升级包文件：{}", uploadFilePath);
    if (!FileUtil.exist(uploadFilePath)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, (Object) "升级包文件不存在");
    }

    if (uploadFilePath.contains("..") || !uploadFilePath.endsWith(".pkg")) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, (Object) "升级包文件名不合法");
    }

    this.checkUpgradeRunning();

    //清空升级日志文件
    FileUtil.writeUtf8String("", this.upgradeConfig.getUpgradeLogFile());


    Path uploadFile = Path.of(uploadFilePath);
    Path upgradePathFile = Path.of(this.upgradeConfig.getUpgradePath(), uploadFile.getFileName().toString());

    try {
      Path upgradePath = upgradePathFile.getParent();
      Files.createDirectories(upgradePath);
      if (!Files.exists(upgradePathFile) || !Files.isSameFile(uploadFile, upgradePathFile)) {
        //升级目录下的文件不存在，或者上传的文件与升级目录下的文件不是同一个文件，此时把上传的文件移动到升级目录下，如果文件已存在则覆盖
        Files.move(uploadFile, upgradePathFile, StandardCopyOption.REPLACE_EXISTING);
        log.info("把升级包文件{}移动到{}", uploadFile, upgradePathFile);
      }
    } catch (IOException e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, e, "升级包文件处理失败");
    }

    String upgradeScript = this.upgradeConfig.getUpgradeScript();
    Path upgradeScriptPath = Path.of(upgradeScript);
    if (!Files.exists(upgradeScriptPath)) {
      log.info("升级脚本{}不存在", upgradeScriptPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, (Object) "无法启动升级程序");
    }

    try {
      Set<PosixFilePermission> posixFilePermissions = Files.getPosixFilePermissions(upgradeScriptPath);
      if (!posixFilePermissions.contains(PosixFilePermission.OWNER_EXECUTE)) {
        posixFilePermissions.add(PosixFilePermission.OWNER_EXECUTE);
        Files.setPosixFilePermissions(upgradeScriptPath, posixFilePermissions);
      }
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, e, "无法启动升级脚本");
    }

    String[] cmd = new String[]{"systemd-run", upgradeScript, upgradePathFile.toString()};
    log.info("开始后台执行升级脚本：{}", String.join(" ", cmd));
    String systemdRunOutput = RuntimeUtil.execForStr(StandardCharsets.UTF_8, cmd);
    log.info("已使用systemd-run在后台启动升级脚本。{}", systemdRunOutput);

    return new UpgradeTask();
  }



  private void checkUpgradeRunning() {
    String upgradePidFilePath = this.upgradeConfig.getUpgradePidFile();
    if (!FileUtil.isFile(upgradePidFilePath)) {
      return;
    }

    String runningPid = FileUtil.readUtf8String(upgradePidFilePath);
    if (!CharSequenceUtil.isNotEmpty(runningPid)) {
      return;
    }

    long pid;
    try {
      pid = Long.parseLong(runningPid.trim());
    } catch (NumberFormatException e) {
      //pid文件中的内容不是数字，直接抛弃
      return;
    }

    boolean pidIsRunning = ProcessHandle.of(pid).isPresent();
    if (pidIsRunning) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.UPGRADE_FAILED, (Object) "已有升级进程在运行，请不要重复升级");
    }

  }

}
