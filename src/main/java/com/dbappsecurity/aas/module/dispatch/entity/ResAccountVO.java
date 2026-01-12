package com.dbappsecurity.aas.module.dispatch.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 账号资源视图类
 *
 * @author stream.shen
 * @ClassName ResAccountVO.java
 * @createTime 2022/12/30 16:47:00
 */
@Data
@Accessors(chain = true)
public class ResAccountVO implements Serializable {
  /**
   * 账号资源ID
   */
  private String accountId;

  /**
   * 账号内容
   */
  private String accountValue;

  /**
   * 账号备注说明
   */
  private String accountComment;

  /**
   * 账号关联的应用ID
   */
  private String appId;
}
