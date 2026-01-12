package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * URL应用资源业务bean对象
 *
 * @author zhen.li
 * @ClassName ResUrlBO.java
 * @createTime 2024/1/23 15:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResUrlBO extends ResUrl {

  /**
   * URL资源ID
   */
  @NotBlank(message = "URL资源ID不能为空")
  @CommaList
  private String urlId;

  /**
   * URL名称
   */
  private String urlName;

}
