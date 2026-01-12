package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.dbappsecurity.aas.module.report.query.entity.TrendVO;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为风险用户行为画像趋势图(风险性分析) 视图类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAnalyzeUserPortraitTrendVO.java
 * @createTime 2022/12/27 17:09:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAnalyzeUserPortraitTrendVO implements Serializable {

  /**
   * 行为风险用户画像访问量趋势集合
   */
  private List<TrendVO> riskBehaviorUserPortraitVisitNumTrendList;

  /**
   * 行为风险用户画像数据量趋势集合
   */
  private List<TrendVO> riskBehaviorUserPortraitDataTagNumTrendList;

  /**
   * 行为风险用户画像下载文件数趋势集合
   */
  private List<TrendVO> riskBehaviorUserPortraitDownloadFileNumTrendList;

  /**
   * 行为风险用户画像上传文件数趋势集合
   */
  private List<TrendVO> riskBehaviorUserPortraitUploadFileNumTrendList;

}
