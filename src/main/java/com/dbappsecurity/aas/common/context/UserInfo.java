package com.dbappsecurity.aas.common.context;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 前端用户信息
 *
 * @author spike.wang
 * @ClassName UserInfo.java
 * @createTime 2022/11/30 22:36:00
 */
@Data
@Accessors(chain = true)
public class UserInfo {


  private String maxAge;


  private String roleId;


  private String userId;


  private String roleName;


  private String tenantId;

  /**
   * 用户名
   */
  private String username;


  private String loginType;


  private String pwdExpire;


  private List<String> roleAuths;


  private Boolean isFirstLogin;


  private String pwdExpireTime;


  private String expire;

}
