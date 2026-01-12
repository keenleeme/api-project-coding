package com.dbappsecurity.aas.module.pcap.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * PCAP分析表 传输类
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
public class PcapAnalysisDTO {

  /**
   * pcap包文件缓存路径
   */
  @NotBlank(message = "pcap包文件路径不能为空")
  @JsonProperty("uploadFilePath")
  private String pcapAnalysisFilePath;
  /**
   * 监听网口
   */
  @NotBlank(message = "监听网口不能为空")
  private String networkPort;
  /**
   * 流放速度
   */
  @JsonUnwrapped
  private PcapAnalysisCommandConfig speed;
}