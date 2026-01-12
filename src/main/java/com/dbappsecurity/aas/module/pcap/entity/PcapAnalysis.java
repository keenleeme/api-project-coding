package com.dbappsecurity.aas.module.pcap.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.module.pcap.entity.enums.PcapAnalysisStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * PCAP分析表
 *
 * @author stream.shen
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_pcap_analysis")
public class PcapAnalysis extends Model<PcapAnalysis> {

  private static final long serialVersionUID = 1L;

  /**
   * PCAP分析主键ID
   */
  @TableId(value = "pcap_analysis_id", type = IdType.ASSIGN_ID)
  private Long pcapAnalysisId;

  /**
   * 文件名称
   */
  @TableField("pcap_analysis_file_name")
  private String pcapAnalysisFileName;

  /**
   * 文件路径
   */
  @TableField(value = "pcap_analysis_file_path", updateStrategy = FieldStrategy.NEVER)
  private String pcapAnalysisFilePath;

  /**
   * 文件大小(byte)
   */
  @OrderByField
  @TableField(value = "pcap_analysis_file_size_byte", updateStrategy = FieldStrategy.NEVER)
  private Long pcapAnalysisFileSizeByte;

  /**
   * 分析命令配置
   */
  @TableField("pcap_analysis_command_config")
  private String pcapAnalysisCommandConfig;

  /**
   * 回放网口
   */
  @TableField("pcap_analysis_playback_network_port")
  private String pcapAnalysisPlaybackNetworkPort;

  /**
   * 上传时间
   */
  @OrderByField
  @TableField(value = "pcap_analysis_upload_time", updateStrategy = FieldStrategy.NEVER)
  private LocalDateTime pcapAnalysisUploadTime;

  /**
   * 状态:1:待分析,2:分析中,3:分析完成,4:分析失败
   */
  @OrderByField
  @TableField("pcap_analysis_status")
  private PcapAnalysisStatusEnum pcapAnalysisStatus;

  /**
   * 最近分析时间
   */
  @OrderByField
  @TableField("pcap_analysis_last_analysis_time")
  private LocalDateTime pcapAnalysisLastAnalysisTime;

  /**
   * 执行详情
   */
  @TableField("pcap_analysis_exec_detail")
  private String pcapAnalysisExecDetail;

  /**
   * 创建时间
   */
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @TableField("deleted")
  private Integer deleted;

  public static final String PCAP_ANALYSIS_ID = "pcap_analysis_id";
  public static final String PCAP_ANALYSIS_FILE_NAME = "pcap_analysis_file_name";
  public static final String PCAP_ANALYSIS_FILE_PATH = "pcap_analysis_file_path";
  public static final String PCAP_ANALYSIS_FILE_SIZE_BYTE = "pcap_analysis_file_size_byte";
  public static final String PCAP_ANALYSIS_PLAYBACK_NETWORK_PORT = "pcap_analysis_playback_network_port";
  public static final String PCAP_ANALYSIS_COMMAND_CONFIG = "pcap_analysis_command_config";
  public static final String PCAP_ANALYSIS_UPLOAD_TIME = "pcap_analysis_upload_time";
  public static final String PCAP_ANALYSIS_STATUS = "pcap_analysis_status";
  public static final String PCAP_ANALYSIS_LAST_ANALYSIS_TIME = "pcap_analysis_last_analysis_time";
  public static final String PCAP_ANALYSIS_EXEC_DETAIL = "pcap_analysis_exec_detail";
  public static final String CREATE_TIME = "create_time";
  public static final String UPDATE_TIME = "update_time";
  public static final String DELETED = "deleted";

  public static PcapAnalysis createInstance(Long pcapAnalysisId, String pcapAnalysisFileName,
                                            String pcapAnalysisFilePath, Long pcapAnalysisFileSizeByte, String pcapAnalysisPlaybackNetworkPort, String pcapAnalysisCommandConfig) {
    return new PcapAnalysis()
            .setPcapAnalysisId(pcapAnalysisId)
            .setPcapAnalysisStatus(PcapAnalysisStatusEnum.TO_BE_ANALYZED)
            .setPcapAnalysisFileName(pcapAnalysisFileName)
            .setPcapAnalysisFilePath(pcapAnalysisFilePath)
            .setPcapAnalysisFileSizeByte(pcapAnalysisFileSizeByte)
            .setPcapAnalysisPlaybackNetworkPort(pcapAnalysisPlaybackNetworkPort)
            .setPcapAnalysisCommandConfig(pcapAnalysisCommandConfig)
            .setPcapAnalysisLastAnalysisTime(LocalDateTime.now())
            .setPcapAnalysisUploadTime(LocalDateTime.now())
            .setPcapAnalysisExecDetail("");
  }

  @Override
  public Serializable pkVal() {
    return this.pcapAnalysisId;
  }
}