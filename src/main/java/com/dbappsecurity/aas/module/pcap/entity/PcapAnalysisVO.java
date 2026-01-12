package com.dbappsecurity.aas.module.pcap.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * PCAP分析表 视图对象
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
public class PcapAnalysisVO implements Serializable {


  /**
   * PCAP分析主键ID
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long pcapAnalysisId;

  /**
   * 文件名称
   */
  private String pcapAnalysisFileName;

  /**
   * 文件大小(byte)
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long pcapAnalysisFileSizeByte;

  /**
   * 回放网口
   */
  private String pcapAnalysisPlaybackNetworkPort;

  /**
   * 分析命令配置
   */
  private String pcapAnalysisCommandConfig;

  /**
   * 上传时间
   */
  private LocalDateTime pcapAnalysisUploadTime;

  /**
   * 状态:1:待分析,2:分析中,3:分析完成,4:分析失败
   */
  private String pcapAnalysisStatus;

  /**
   * 最近分析时间
   */
  private LocalDateTime pcapAnalysisLastAnalysisTime;

  /**
   * 执行详情
   */
  private String pcapAnalysisExecDetail;

  public PcapAnalysisVO() {
  }

  public PcapAnalysisVO(PcapAnalysis pcapAnalysis) {
    //TODO:
  }
}