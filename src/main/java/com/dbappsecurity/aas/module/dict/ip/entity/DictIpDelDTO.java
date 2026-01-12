package com.dbappsecurity.aas.module.dict.ip.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * IP字典删除传输类
 *
 * @author zhen.li
 * @ClassName DictIpDelDTO.java
 * @createTime 2025/2/18 11:04:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DictIpDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -3446001198623283154L;

  /**
   * IP字典ID
   */
  @CommaStr2List
  private List<Long> ipDictId;

}
