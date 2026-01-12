package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.resources.entity.AccountPickConfig;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 所有账号提取配置信息
 *
 * @author zhen.li
 * @ClassName AllAccountPickConfigsVO.java
 * @createTime 2022/9/6 10:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AllAccountPickConfigsVO implements Serializable {

  private static final long serialVersionUID = 8847743969984073125L;

  /**
   * 自动提取账号配置
   */
  private AccountPickConfig accountPickConfig;

  /**
   * 用户添加账号提取配置
   */
  private List<AllAccountPickVO> accountPickAll;

}
