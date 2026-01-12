package com.dbappsecurity.aas.module.license.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * License激活参数
 *
 * @author spike.wang
 * @ClassName LicenseActiveParamDTO.java
 * @createTime 2022/9/17 17:45:00
 */
@Data
@Accessors(chain = true)
public class LicenseActiveParamDTO {

  /**
   * 产品识别码
   */
  @NotBlank(message = "产品识别码不能为空")
  private String productSN;

  /**
   * 许可接收邮箱
   */
  private String licenseReceiverEmail;


}
