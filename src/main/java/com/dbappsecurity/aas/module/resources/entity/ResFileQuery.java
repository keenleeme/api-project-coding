package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.time.LocalDateTime;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 文件资源分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResFileQuery extends SubstepQuery {

  /**
   * 查询范围开始时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime discoverStartTime;

  /**
   * 查询范围结束时间戳（Unix毫秒）
   */
  private LocalDateTime discoverEndTime;

  /**
   * 数据标签名称(多个用‘,’拼接)
   */
  private String dataTagName;
  /**
   * 数据标签名称(多个用‘,’拼接)
   */
  private String dataTagNameAnd;
  /**
   * 敏感数据标签名称(多个用‘,’拼接)
   */
  private String sensitiveDataTag;

  /**
   * 查询活跃开始时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 查询活跃结束时间戳（Unix毫秒）
   * <p>必须
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * 文件名称(前后模糊查询，英文逗号隔开)
   */
  @LikeEscape
  private String fileName;

  /**
   * 文件类型(英文逗号隔开)
   */
  @CommaList
  private String fileType;

  /**
   * 文件大小大于等于(bytes)
   */
  private String fileSizeGe;

  /**
   * 文件大小小于等于(bytes)
   */
  private String fileSizeLe;

  /**
   * 应用资源ID(英文逗号隔开)
   */
  @CommaList
  private String appId;

  /**
   * 文件资源ID (英文逗号隔开)
   */
  @CommaList
  private String fileResId;

  @Valid
  @JsonUnwrapped
  private Pages pages;

  /**
   * 文件上传次数 大于
   */
  private String fileUploadCountGe;
  /**
   * 文件上传次数 小于
   */
  private String fileUploadCountLe;
  /**
   * 文件下载次数 大于
   */
  private String fileDownloadCountGe;
  /**
   * 文件下载次数 小于
   */
  private String fileDownloadCountLe;
}
