package com.dbappsecurity.aas.module.license.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * License文件激活方式结果
 *
 * @author spike.wang
 * @ClassName LicenseFileActiveResultDTO.java
 * @createTime 2022/9/20 9:56:00
 */
@Data
@Accessors(chain = true)
public class LicenseFileActiveResultDTO implements Serializable {

  /**
   * 许可文件激活是否成功，true - 激活成功，false - 激活失败
   */
  private Boolean licenseFileActiveSuccess;

  /**
   * 许可导入警告信息
   */
  private String licenseImportWarningInfo;

}
