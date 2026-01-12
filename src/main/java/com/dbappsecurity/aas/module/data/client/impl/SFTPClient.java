package com.dbappsecurity.aas.module.data.client.impl;

import cn.hutool.core.io.file.PathUtil;
import cn.hutool.extra.ftp.FtpException;
import cn.hutool.extra.ssh.JschRuntimeException;
import cn.hutool.extra.ssh.JschUtil;
import cn.hutool.extra.ssh.Sftp;
import cn.hutool.extra.ssh.Sftp.Mode;
import com.dbappsecurity.aas.module.data.client.IFileClient;
import com.jcraft.jsch.Session;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * SFTP客户端实现
 *
 * @author spike.wang
 * @ClassName SFTPClient.java
 * @createTime 2022/8/1 16:36:00
 */
@Slf4j
public class SFTPClient implements IFileClient {

  /**
   * SFTP默认端口
   */
  private static final int DEFAULT_PORT = 22;

  private final Sftp sftp;

  /**
   * 构建SFTP客户端
   *
   * @param host     SFTP地址
   * @param port     SFTP端口
   * @param userName SFTP账号
   * @param password SFTP密码
   *
   * @author spike.wang
   * @date 2022/8/8 10:56
   */
  public SFTPClient(String host, Integer port, String userName, String password) {
    port = port == null || port <= 0 ? DEFAULT_PORT : port;
    try {
      //手动初始化session，不让hutool走缓存。60秒的连接超时，和FTP实现的默认超时时间保持一致
      Session session = JschUtil.openSession(host, port, userName, password, 60_000);
      this.sftp = new Sftp(session, StandardCharsets.UTF_8);
    } catch (JschRuntimeException e) {
      log.warn("无法建立SFTP连接", e);
      String message = e.getLocalizedMessage();
      if (message.contains("java.net.ConnectException")) {
        throw new FtpException("SFTP网络连接失败");
      } else {
        throw new FtpException("SFTP用户登录失败");
      }
    }
  }


  @Override
  public IFileClient setExtraParams(Map<String, String> extraParams) {
    //TODO 将来再实现
    return this;
  }

  @Override
  public IFileClient uploadFile(Path localFile, Path remoteFilePath) throws FtpException {
    try {
      this.sftp.mkDirs(remoteFilePath.getParent().toAbsolutePath().toString());
    } catch (JschRuntimeException e) {
      log.warn("SFTP创建远程目录失败", e);
      throw new FtpException("SFTP创建远程目录失败");
    }
    try {
      this.sftp.put(localFile.toString(), remoteFilePath.toString(), Mode.OVERWRITE);
    } catch (JschRuntimeException e) {
      log.warn("SFTP上传文件出现异常", e);
      //暂时不知道如何细分这些异常，先一律认为是网络连接异常，这个异常的概率大
      throw new FtpException("SFTP上传文件网络连接失败");
    }

    return this;
  }

  @Override
  public IFileClient downloadFile(Path remoteFilePath, Path localFile) throws FtpException {
    log.info("从SFTP远端下载文件：{} 到本地：{}", remoteFilePath, localFile);
    boolean remoteFileExists;
    try {
      remoteFileExists = this.sftp.exist(remoteFilePath.toString());
    } catch (JschRuntimeException e) {
      log.warn("检查SFTP远端文件是否存在出现异常", e);
      throw new FtpException("无法获取SFTP远端文件的状态");
    }
    if (!remoteFileExists) {
      throw new FtpException("远端文件不存在");
    }
    PathUtil.del(localFile);
    PathUtil.mkParentDirs(localFile);
    try {
      this.sftp.download(remoteFilePath.toString(), localFile.toFile());
    } catch (JschRuntimeException e) {
      log.warn("SFTP下载文件出现异常", e);
      //暂时不知道如何细分这些异常，先一律认为是网络连接异常，这个异常的概率大
      throw new FtpException("SFTP下载文件网络连接失败");
    }

    return this;
  }

  @Override
  public IFileClient deleteQuietly(Path remoteFilePath) {
    try {
      String removeFile = remoteFilePath.toString();
      if (this.sftp.exist(removeFile)) {
        //要删除的一般情况下是文件，如果删除失败，则考虑是不是目录，按目录再删一次，如果按目录也删失败了就不管了
        boolean deleteSuccess = this.sftp.delFile(removeFile);
        if (!deleteSuccess) {
          this.sftp.delDir(removeFile);
        }
      }
    } catch (Exception e) {
      log.debug("SFTP删除远程文件失败，已忽略", e);
    }

    return this;
  }

  @Override
  public boolean remoteFileExists(Path remoteFilePath) {
    String remoteFilePathString = remoteFilePath.toString();
    try {
      return this.sftp.exist(remoteFilePathString) && !this.sftp.isDir(remoteFilePathString);
    } catch (JschRuntimeException e) {
      log.warn("检查SFTP远端文件是否存在出现异常", e);
      throw new FtpException("无法获取SFTP远端文件的状态");
    }
  }

  @Override
  public void close() {
    try {
      this.sftp.close();
    } catch (Exception e) {
      log.warn("SFTP客户端关闭失败，已忽略", e);
    }
  }
}
