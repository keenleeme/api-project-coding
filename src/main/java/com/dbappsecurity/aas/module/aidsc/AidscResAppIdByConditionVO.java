package com.dbappsecurity.aas.module.aidsc;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Aidsc获取应用资源主键Id查询视图类实体类
 *
 * @author stream.shen
 * @ClassName AidscResAppIdByConditionVO.java
 * @createTime 2025/8/18 15:07:00
 */
@Data
@Accessors(chain = true)
public class AidscResAppIdByConditionVO implements Serializable {

  /**
   * IP端口同应用主键ID映射关系
   */
  private String appIpPortMappings;

}
