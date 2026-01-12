package com.dbappsecurity.aas.module.dict.ip.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * IP字典状态 业务对象
 *
 * @author zhen.li
 * @ClassName DictIpStatusBO.java
 * @createTime 2022/12/16 17:14:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DictIpStatusBO implements Serializable {

  private static final long serialVersionUID = -3333357646896953668L;

  /**
   * IP字典ID
   */
  @NotBlank(message = "IP字典ID不能为空")
  @CommaList
  private String ipDictId;

  /**
   * IP字典状态
   */
  @NotBlank(message = "IP字典状态不能为空")
  private String ipDictStatus;

}
