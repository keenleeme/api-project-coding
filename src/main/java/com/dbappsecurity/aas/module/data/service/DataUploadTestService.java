package com.dbappsecurity.aas.module.data.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.ftp.FtpException;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.data.client.FileClientBuilder;
import com.dbappsecurity.aas.module.data.client.IFileClient;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfigTestVO;
import java.io.File;
import java.nio.file.Path;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * 数据上传测试服务
 *
 * @author spike.wang
 * @ClassName DataUploadTestService.java
 * @createTime 2022/7/26 17:20:00
 */
@Slf4j
@Service
public class DataUploadTestService {


  private final DataConfigService dataConfigService;

  private final AppConfig appConfig;

  public DataUploadTestService(DataConfigService dataConfigService, AppConfig appConfig) {
    this.dataConfigService = dataConfigService;
    this.appConfig = appConfig;
  }

  /**
   * 远程备份连接测试，测试上传一个文件，上传成功即认为测试成功
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfigTestVO 测试结果对象
   *
   * @author spike.wang
   * @date 2022/8/8 20:26
   */
  public DataRemoteBackupConfigTestVO remoteBackupTest() {
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    //远程路径
    String cachePath = this.appConfig.getCachePath();
    //本地上传的临时文件
    File tempFile = null;
    //测试结果
    DataRemoteBackupConfigTestVO testResult = new DataRemoteBackupConfigTestVO();

    try (IFileClient fileClient = FileClientBuilder.buildClient(dataRemoteBackupConfig)) {
      //本地上传的临时文件名
      String tempFileName = "ftp-test-" + IdUtil.simpleUUID() + ".tmp";
      //创建此临时文件，包括父目录。文件内容为空
      tempFile = FileUtil.touch(cachePath, tempFileName);
      //上传到的远程路径
      Path remotePath = Path.of(dataRemoteBackupConfig.getDataRemoteBackupPath(), tempFileName);
      //上传文件
      fileClient.uploadFile(tempFile.toPath(), remotePath);
      //上传成功之后，删除文件，删除文件不会抛出任何异常
      fileClient.deleteQuietly(remotePath);
      //走到这里认为上传成功无异常
      testResult.setRemoteBackupTestSuccess(true)
          .setRemoteBackupTestDesc("成功");
    } catch (FtpException e) {
      //FtpException为程序主动抛出，里面包含了重要的错误信息，可以直接暴露给客户
      testResult.setRemoteBackupTestSuccess(false)
          .setRemoteBackupTestDesc(e.getLocalizedMessage());
    } catch (Exception e) {
      //其他异常，可能包含敏感信息，不能直接暴露给客户
      testResult.setRemoteBackupTestSuccess(false)
          .setRemoteBackupTestDesc("测试失败：未知错误");
    } finally {
      //本地的临时文件在测试完毕后删除
      FileUtils.deleteQuietly(tempFile);
    }

    return testResult;
  }
}
