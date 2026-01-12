package com.dbappsecurity.aas.module.policy.ssl.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ssl证书策略配置删除传输类
 *
 * @author zhen.li
 * @ClassName PolicySslCertDelDTO.java
 * @createTime 2025/2/18 11:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicySslCertDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 5846327798630983049L;

  /**
   * ssl证书策略配置表ID
   */
  @CommaStr2List
  private List<Long> policySslCertId;

}
