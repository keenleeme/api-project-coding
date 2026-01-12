package com.dbappsecurity.aas.module.license.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * License文件激活参数
 *
 * @author spike.wang
 * @ClassName LicenseFileActiveParamDTO.java
 * @createTime 2022/9/20 9:58:00
 */
@Data
public class LicenseFileActiveParamDTO {

  /**
   * 许可激活文件路径
   */
  @NotBlank(message = "许可激活文件路径不能为空")
  private String licenseActiveFilePath;

}
