package com.dbappsecurity.aas.module.license.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 产品在线激活结果DTO
 *
 * @author spike.wang
 * @ClassName LicenseOnlineActiveResultDTO.java
 * @createTime 2022/9/17 17:43:00
 */
@Data
@Accessors(chain = true)
public class LicenseOnlineActiveResultDTO implements Serializable {

  /**
   * 在线激活结果：
   *
   * 0：自动激活成功，许可已自动保存
   * 1：激活请求已受理，但是合同有非标项，需要走人工审批流程
   * 2：激活请求已受理，但是此设备重复申请，需要走人工审批流程
   */
  private Integer licenseOnlineActiveResult;


}
