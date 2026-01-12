package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.ResFile;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 文件基础信息视图类
 *
 * @author stream.shen
 * @ClassName FileBaseInfoVO.java
 * @createTime 2022/7/4 21:04:00
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class FileBaseInfoVO extends BaseInfoVO {

  /**
   * 文件名称
   */
  private String fileName;

  /**
   * 文件类型名称
   */
  private String fileTypeName;

  /**
   * 文件大小
   */
  private Long fileSize;

  /**
   * 文件曾用名(英文逗号隔开)
   */
  private String fileFormerName;

  /**
   * 文件分级
   */
  private String fileLevel;
  /**
   * 文件分类
   */
  private String fileClass;

  /**
   * 文件涉及的IP数量(去重)
   */
  private Long fileRelateIpCount;

  /**
   * 文件传输次数总量
   */
  private Long fileTransferTotalCount;

  /**
   * 文件告警数量
   */
  private Long fileAlarmCount;

  public FileBaseInfoVO(ReportQueryDTO reportQueryDTO) {
    super(reportQueryDTO);
  }

  public FileBaseInfoVO setResFileInfo(ResFile resFile) {
    this.fileName = resFile.getFileName();
    this.fileTypeName = resFile.getFileType();
    this.fileSize = resFile.getFileSize();
    return this;
  }

}
