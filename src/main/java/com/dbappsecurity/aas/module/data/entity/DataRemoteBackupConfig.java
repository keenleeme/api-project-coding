package com.dbappsecurity.aas.module.data.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import java.io.Serializable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

/**
 * 数据远程备份配置
 *
 * @author spike.wang
 * @ClassName DataRemoteBackupConfig.java
 * @createTime 2022/7/24 18:46:00
 */
@Data
public class DataRemoteBackupConfig implements Serializable {

  private static final String CONFIG_GROUP = "dataRemoteBackup";


  public static final String PROTOCOL_FTP = "FTP";


  public static final String PROTOCOL_SFTP = "SFTP";

  /**
   * 是否启用数据远程备份
   */
  @Range(min = 0, max = 1, message = "数据远程备份是否启用只能选择启用或禁用")
  @SystemConfigField(group = CONFIG_GROUP, key = "enable")
  private Integer dataRemoteBackupEnable;

  /**
   * 数据远程备份协议
   */
  @Pattern(regexp = "^S?FTP$", message = "数据远程备份协议只能选择FTP或SFTP")
  @SystemConfigField(group = CONFIG_GROUP, key = "protocol")
  private String dataRemoteBackupProtocol;

  /**
   * 数据远程备份地址
   */
  @NotEmpty(message = "数据远程备份地址不能为空")
  @SystemConfigField(group = CONFIG_GROUP, key = "host")
  private String dataRemoteBackupHost;

  /**
   * 数据远程备份端口
   */
  @Range(min = 1, max = 65535, message = "数据远程备份地址的端口号只能在1-65535之间")
  @SystemConfigField(group = CONFIG_GROUP, key = "port")
  private Integer dataRemoteBackupPort;

  /**
   * 数据远程备份登录账号
   */
  @NotEmpty(message = "数据远程备份的账号不能为空")
  @SystemConfigField(group = CONFIG_GROUP, key = "username")
  private String dataRemoteBackupUsername;

  /**
   * 数据远程备份登录密码
   */
  @JsonProperty(access = Access.WRITE_ONLY)
  @SystemConfigField(group = CONFIG_GROUP, key = "password", ignoreNullUpdate = true, encrypt = true)
  private String dataRemoteBackupPassword;

  /**
   * 数据远程备份的远程路径
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "remotePath")
  private String dataRemoteBackupPath;

  /**
   * 数据远程备份其他配置（内部使用）
   */
  @JsonIgnore
  @SystemConfigField(group = CONFIG_GROUP, key = "extraConfig", readonly = true)
  private String extraConfig;
}
