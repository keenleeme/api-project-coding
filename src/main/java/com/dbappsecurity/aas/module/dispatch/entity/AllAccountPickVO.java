package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.dbappsecurity.aas.module.resources.entity.AccountPickVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号提取配置信息视图类
 *
 * @author stream.shen
 * @ClassName AllAccountPickVO.java
 * @createTime 2023/8/28 10:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllAccountPickVO extends AccountPickVO {

  /**
   * 应用的IP端口列表
   */
  @CommaStr2List
  private String appIpPorts;

}
