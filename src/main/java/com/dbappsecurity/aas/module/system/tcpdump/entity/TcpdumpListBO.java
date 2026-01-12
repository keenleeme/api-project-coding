package com.dbappsecurity.aas.module.system.tcpdump.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName TcpdumpDeleteParams.java
 * @Description tcpdump删除接口参数实体类
 * @createTime 2020/1/10 15:24:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TcpdumpListBO implements Serializable {

  @Serial
  private static final long serialVersionUID = -1468054363416976144L;

  /**
   * 抓包网口名称
   */
  @NotBlank(message = "抓包网口名称不能为空")
  private String networkName;

  /**
   * 抓包过滤串
   */
  private String filterString;

  /**
   * 最大抓包时间
   */
  @NotNull(message = "最大抓包时间不能为空")
  private Integer maxTcpdumpTime;

  /**
   * 最大抓包文件大小
   */
  @NotNull(message = "最大抓包文件大小不能为空")
  private Integer maxTcpdumpFileSize;

}
