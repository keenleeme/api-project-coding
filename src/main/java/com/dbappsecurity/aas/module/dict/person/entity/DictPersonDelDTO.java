package com.dbappsecurity.aas.module.dict.person.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人员信息删除传输类
 *
 * @author zhen.li
 * @ClassName DictPersonDelDTO.java
 * @createTime 2025/2/18 10:55:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DictPersonDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 7860882028499740113L;

  /**
   * 人员信息字典ID
   */
  @CommaStr2List
  private List<Long> personId;

}
