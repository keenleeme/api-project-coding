package com.dbappsecurity.aas.module.data.client.impl;

import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.extra.ftp.Ftp;
import cn.hutool.extra.ftp.FtpConfig;
import cn.hutool.extra.ftp.FtpException;
import cn.hutool.extra.ftp.FtpMode;
import com.dbappsecurity.aas.module.data.client.IFileClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * FTP客户端实现
 *
 * @author spike.wang
 * @ClassName FTP.java
 * @createTime 2022/8/1 15:09:00
 */
@Slf4j
public class FTPClient implements IFileClient {

  private final Ftp ftp;

  /**
   * 构建FTP客户端
   *
   * @param host     FTP主机
   * @param port     FTP端口
   * @param userName FTP账号
   * @param password FTP密码
   *
   * @author spike.wang
   * @date 2022/8/8 10:21
   */
  public FTPClient(String host, Integer port, String userName, String password) {
    port = port == null || port <= 0 ? Ftp.DEFAULT_PORT : port;
    FtpConfig ftpConfig = new FtpConfig()
        .setHost(host)
        .setPort(port)
        .setUser(userName)
        .setPassword(password)
        .setCharset(StandardCharsets.UTF_8);
    try {
      //写死被动模式，绝大多数场景均适用
      this.ftp = new Ftp(ftpConfig, FtpMode.Passive);
      //操作之后不需要回到当前目录，节省命令数量
      this.ftp.setBackToPwd(false);
    } catch (IORuntimeException e) {
      log.warn("FTP客户端连接失败", e);
      throw new FtpException("FTP网络连接失败");
    } catch (FtpException e) {
      log.warn("FTP客户端登录失败", e);
      throw new FtpException("FTP用户登录失败");
    }
  }


  @Override
  public IFileClient setExtraParams(Map<String, String> extraParams) {
    //后面再实现
    return this;
  }


  @Override
  public IFileClient uploadFile(Path localFile, Path remoteFilePath) throws FtpException {
    //远程文件名称
    String fileName = remoteFilePath.getFileName().toString();
    //远程路径名
    String pathName = remoteFilePath.getParent().toString();
    try {
      this.ftp.upload(pathName, fileName, localFile.toFile());
    } catch (IORuntimeException e) {
      log.warn("FTP上传文件出现IO异常", e);
      throw new FtpException("FTP上传文件失败：连接异常");
    }

    return this;
  }

  @Override
  public IFileClient downloadFile(Path remoteFilePath, Path localFile) throws FtpException {
    PathUtil.del(localFile);
    try {
      //下载文件到本地，下载时，本地路径如果不存在则自动创建
      this.ftp.download(remoteFilePath.toString(), localFile.toFile());
    } catch (IORuntimeException e) {
      log.warn("FTP下载文件出现IO异常", e);
      throw new FtpException("FTP下载文件失败：连接异常");
    }
    return this;
  }


  @Override
  public IFileClient deleteQuietly(Path remoteFilePath) {
    try {
      //远程要删除的文件路径
      String removeFile = remoteFilePath.toString();
      if (this.ftp.exist(removeFile)) {
        //要删除的一般情况下是文件，如果删除失败，则考虑是不是目录，按目录再删一次，如果按目录也删失败了就不管了
        boolean deleteSuccess = this.ftp.delFile(removeFile);
        if (!deleteSuccess) {
          this.ftp.delDir(removeFile);
        }
      }
    } catch (Exception e) {
      log.debug("FTP删除远程文件失败，已忽略", e);
    }

    return this;
  }

  @Override
  public boolean remoteFileExists(Path remoteFilePath) {
    try {
      String remoteFilePathString = remoteFilePath.toString();
      return this.ftp.exist(remoteFilePathString) && !this.ftp.isDir(remoteFilePathString);
    } catch (IORuntimeException e) {
      log.warn("检查FTP远端文件是否存在时出现异常", e);
      throw new FtpException("获取FTP远端文件状态失败");
    }
  }


  @Override
  public void close() {
    try {
      this.ftp.close();
    } catch (Exception e) {
      log.warn("FTP客户端退出失败，忽略异常", e);
    }
  }
}
