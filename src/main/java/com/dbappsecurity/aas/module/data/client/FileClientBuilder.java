package com.dbappsecurity.aas.module.data.client;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.ftp.FtpException;
import com.dbappsecurity.aas.module.data.client.impl.FTPClient;
import com.dbappsecurity.aas.module.data.client.impl.SFTPClient;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 文件客户端构造器
 *
 * @author spike.wang
 * @ClassName FileClientBuilder.java
 * @createTime 2022/8/1 20:04:00
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileClientBuilder {

  /**
   * 根据数据远程备份配置，构建客户端
   *
   * @param dataRemoteBackupConfig 数据远程备份配置
   *
   * @return com.dbappsecurity.aas.module.data.client.IFileClient 根据配置信息构建出的客户端
   *
   * @author spike.wang
   * @date 2022/8/8 14:28
   */
  public static IFileClient buildClient(DataRemoteBackupConfig dataRemoteBackupConfig) {
    String host = dataRemoteBackupConfig.getDataRemoteBackupHost();
    Integer port = dataRemoteBackupConfig.getDataRemoteBackupPort();
    String user = dataRemoteBackupConfig.getDataRemoteBackupUsername();
    String password = dataRemoteBackupConfig.getDataRemoteBackupPassword();

    String protocol = dataRemoteBackupConfig.getDataRemoteBackupProtocol();
    IFileClient fileClient;
    if (DataRemoteBackupConfig.PROTOCOL_FTP.equals(protocol)) {
      fileClient = new FTPClient(host, port, user, password);
    } else if (DataRemoteBackupConfig.PROTOCOL_SFTP.equals(protocol)) {
      fileClient = new SFTPClient(host, port, user, password);
    } else {
      throw new FtpException("文件发送协议" + protocol + "无法识别");
    }

    String extraConfig = dataRemoteBackupConfig.getExtraConfig();
    if ((CharSequenceUtil.isNotEmpty(extraConfig))) {
      Map<String, String> map = JacksonUtil.readJsonString(extraConfig, Map.class);
      fileClient.setExtraParams(map);
    }

    return fileClient;
  }

}
