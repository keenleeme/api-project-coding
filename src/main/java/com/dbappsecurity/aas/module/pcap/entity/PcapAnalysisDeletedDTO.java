package com.dbappsecurity.aas.module.pcap.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * PCAP分析任务删除DTO
 *
 * @author stream.shen
 * @ClassName PcapAnalysisDeletedDTO.java
 * @createTime 2025/9/18 18:51:00
 */
@Data
@Accessors(chain = true)
public class PcapAnalysisDeletedDTO {

  @CommaStr2List
  private List<String> pcapAnalysisId;

}
