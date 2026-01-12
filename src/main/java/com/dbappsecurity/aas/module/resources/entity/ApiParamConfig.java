package com.dbappsecurity.aas.module.resources.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author stream.shen
 * @ClassName ApiParamConfig.java
 * @createTime 2022/8/20 11:32:00
 */
@Data
@Accessors(chain = true)
public class ApiParamConfig implements Serializable {

  /**
   * api参数序列号
   */
  private Integer  apiParamIndex;

  /**
   * 参数名称(由前端自动生成)
   */
  private String apiParamName;

  /**
   * 参数实例值
   */
  private String apiParamExample;

}
