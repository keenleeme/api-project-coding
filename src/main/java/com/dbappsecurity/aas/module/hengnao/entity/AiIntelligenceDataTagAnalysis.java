package com.dbappsecurity.aas.module.hengnao.entity;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * AI解读业务敏感数据分析描述类
 *
 * @author zhen.li
 * @ClassName AiIntelligenceDataTagAnalysis.java
 * @createTime 2024/7/1 19:12:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AiIntelligenceDataTagAnalysis {

  /**
   * 业务敏感数据
   */
  private String tag;

  /**
   * 业务敏感数据分析描述
   */
  private String analysis;

  /**
   * 数据标签高亮信息
   */
  private List<AiIntelligenceDataTagSource> source;

  /**
   * 审计日志ID
   */
  private String auditId;

  @Data
  @Accessors(chain = true)
  private static class AiIntelligenceDataTagSource {

    /**
     * 高亮位置 url,req,res
     */
    private String location;

    /**
     * 高亮文本信息
     */
    private List<String> text;

  }

}
