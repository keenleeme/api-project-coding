package com.dbappsecurity.aas.module.license.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 产品识别码数据DTO
 *
 * @author spike.wang
 * @ClassName ProductSNDTO.java
 * @createTime 2022/9/17 16:58:00
 */
@Data
@Accessors(chain = true)
public class ProductSNDTO implements Serializable {

  /**
   * 产品识别码
   */
  private String productSN;

  /**
   * 产品识别码来源：bios不允许用户修改，input用户输入，允许用户修改
   */
  private String productSNFrom;


}
