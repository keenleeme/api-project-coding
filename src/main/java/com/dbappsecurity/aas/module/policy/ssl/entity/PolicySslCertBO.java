package com.dbappsecurity.aas.module.policy.ssl.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * ssl证书策略配置表 业务bean对象
 *
 * @author stream.shen

 * @createTime 2023/03/30 17:38:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PolicySslCertBO extends PolicySslCert {

  /**
   * ssl证书文件路径
   */
  @JsonProperty("uploadFilePath")
  private String policySslCertFilePath;

}
