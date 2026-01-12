package com.dbappsecurity.aas.module.pcap.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * PCAP重放任务删除事件类
 *
 * @author stream.shen
 * @ClassName PcapAnalysisDeletedEvent.java
 * @createTime 2025/9/18 19:40:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class PcapAnalysisDeletedEvent {

  private List<PcapAnalysis> pcapAnalyses;

}
