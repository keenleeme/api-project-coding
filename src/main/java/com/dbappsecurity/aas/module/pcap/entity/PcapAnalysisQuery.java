package com.dbappsecurity.aas.module.pcap.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * PCAP分析表 查询条件
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class PcapAnalysisQuery extends SubstepQuery implements Serializable {

  /**
   * 文件名称
   */
  private String pcapAnalysisFileName;

  /**
   * 状态
   */
  @CommaList
  private String pcapAnalysisStatus;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}