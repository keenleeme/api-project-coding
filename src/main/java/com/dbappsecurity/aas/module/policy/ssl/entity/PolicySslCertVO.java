package com.dbappsecurity.aas.module.policy.ssl.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * ssl证书策略配置表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2023/03/30 17:38:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicySslCertVO extends PolicySslCert {

  /**
   * ssl证书私钥文件名称
   */
  private String policySslCertFileName;

  /**
   * ssl证书策略创建时间(Unix时间戳)
   */
  private LocalDateTime policySslCertCreateTime;

}
