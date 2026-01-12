package com.dbappsecurity.aas.module.data.client;

import cn.hutool.extra.ftp.FtpException;
import java.nio.file.Path;
import java.util.Map;

/**
 * 文件传输客户端抽象接口，对FTP、SFTP等协议进行二次封装，提供统一的对外暴露行为
 *
 * @author spike.wang
 * @ClassName IFileClient.java
 * @createTime 2022/8/1 15:00:00
 */
public interface IFileClient extends AutoCloseable {

  /**
   * 设置其他参数（参数来源为人工进后台设置）
   *
   * @param extraParams 其他参数列表
   *
   * @return com.dbappsecurity.aas.module.data.client.IFileClient 文件传输客户端自身，用于链式调用
   *
   * @author spike.wang
   * @date 2022/8/8 14:31
   */
  IFileClient setExtraParams(Map<String, String> extraParams);

  /**
   * 上传文件到远程
   *
   * @param localFile      本地文件Path
   * @param remoteFilePath 远程文件Path
   *
   * @return com.dbappsecurity.aas.module.data.client.IFileClient 文件传输客户端自身，用于链式调用
   *
   * @author spike.wang
   * @date 2022/8/8 14:32
   */
  IFileClient uploadFile(Path localFile, Path remoteFilePath) throws FtpException;

  /**
   * 下载文件到本地
   *
   * @param remoteFilePath 远程文件Path
   * @param localFile      本地文件Path
   *
   * @return com.dbappsecurity.aas.module.data.client.IFileClient 文件传输客户端自身，用于链式调用
   *
   * @author spike.wang
   * @date 2022/8/8 14:33
   */
  IFileClient downloadFile(Path remoteFilePath, Path localFile) throws FtpException;

  /**
   * 删除远程文件，删除失败也不会抛异常
   *
   * @param remoteFilePath 要删除的远程文件路径
   *
   * @return com.dbappsecurity.aas.module.data.client.IFileClient 文件传输客户端自身，用于链式调用
   *
   * @author spike.wang
   * @date 2022/8/8 14:34
   */
  IFileClient deleteQuietly(Path remoteFilePath);

  /**
   * 检查远程文件是否存在
   *
   * @param remoteFilePath 远程文件Path
   *
   * @return boolean true - 远程文件存在，false - 远程文件不存在
   *
   * @author spike.wang
   * @date 2022/9/16 17:24
   */
  boolean remoteFileExists(Path remoteFilePath);

  @Override
  void close();
}
