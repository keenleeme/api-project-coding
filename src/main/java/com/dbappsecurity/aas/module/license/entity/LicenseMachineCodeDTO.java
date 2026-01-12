package com.dbappsecurity.aas.module.license.entity;


import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 许可机器码数据传输对象
 *
 * @author spike.wang
 * @ClassName LicenseMachineCodeDTO.java
 * @createTime 2024/11/21 20:39:00
 */
@Data
@Accessors(chain = true)
public class LicenseMachineCodeDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -2794260184699913192L;

  /**
   * 机器码
   */
  private String machineCode;

}