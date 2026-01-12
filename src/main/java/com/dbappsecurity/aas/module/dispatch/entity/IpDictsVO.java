package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.enums.SourceEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * IP字典视图类
 *
 * @author stream.shen
 * @ClassName AllIpDictVO.java
 * @createTime 2022/4/24 14:25:00
 */
@Data
@Accessors(chain = true)
public class IpDictsVO implements Serializable {
  /**
   * IP字典ID
   */
  private String ipDictId;

  /**
   * IP字典名称
   */
  private String ipDictName;

  /**
   * IP表达式
   */
  private String ipDictExpression;

  /**
   * IP字典来源
   */
  private SourceEnum ipDictSource;

  /**
   * IP字典指定地域名称
   */
  private String ipDictRegionName;
}
