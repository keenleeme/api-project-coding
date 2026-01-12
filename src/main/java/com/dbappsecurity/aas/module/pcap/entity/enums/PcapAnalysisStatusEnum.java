package com.dbappsecurity.aas.module.pcap.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * PCAP分析状态枚举
 *
 * @author stream.shen
 * @ClassName PcapAnalysisStatusEnum.java
 * @createTime 2025/9/22 9:56:00
 */
@Getter
@AllArgsConstructor
public enum PcapAnalysisStatusEnum {

  TO_BE_ANALYZED("toBeAnalyzed", "待分析"),
  ANALYZING("analyzing", "分析中"),
  ANALYSIS_COMPLETED("analysisCompleted", "分析完成"),
  ANALYSIS_FAILED("analysisFailed", "分析失败");

  @EnumValue
  @JsonValue
  private final String value;

  private final String desc;

  @Override
  public String toString() {
    return this.value;
  }

}