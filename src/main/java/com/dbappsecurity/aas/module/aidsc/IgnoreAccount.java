package com.dbappsecurity.aas.module.aidsc;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName IgnoreAccount.java
 * @createTime 2023/3/14 11:27:00
 */
@Data
@Accessors(chain = true)
public class IgnoreAccount{
  /**
   * 应用端口
   */
  private Integer dport;
  /**
   * 应用IP
   */
  private String dip;
  /**
   * 账号值
   */
  private String loginUser;
  /**
   * 账号主键ID
   */
  private String accountId;
}
