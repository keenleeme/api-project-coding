package com.dbappsecurity.aas.module.dispatch.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ssl 策略下发视图类
 *
 * @author stream.shen
 * @ClassName AllSslCertPolicyVO.java
 * @createTime 2023/3/31 16:50:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllSslCertPolicyVO implements Serializable {

  /**
   * ssl证书策略配置主键ID
   */
  private String policySslCertId;

  /**
   * ssl证书私钥名称
   */
  private String policySslCertKey;

  /**
   * ssl证书私钥密码
   */
  private String policySslCertPassword;

  /**
   * ssl证书私钥文件路径
   */
  private String policySslCertFilePath;

  /**
   * ssl证书私钥文件MD5
   */
  private String policySslCertFileMd5;

}
