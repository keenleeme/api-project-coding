package com.dbappsecurity.aas.module.risk.behavior.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 行为风险分析二次封装链路图连线信息类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorAnalyzeSecondaryPackagingLinkInfo.java
 * @createTime 2023/3/21 15:15:00
 */
@Data
@Accessors(chain = true)
public class RiskBehaviorAnalyzeSecondaryPackagingLinkInfo implements Serializable {

  /**
   * API路径
   */
  private String apiUrl;

  /**
   * API请求方式
   */
  private String apiMethod;

  /**
   * API访问数量
   */
  private Long apiVisitNum;

  /**
   * 数据标签详情集合
   */
  private List<DataTagHitDetailsInfo> dataTagHitDetailsInfoList;

  public  RiskBehaviorAnalyzeSecondaryPackagingLinkInfo setDataTagHitDetailsInfoList(Map<String, List<String>> dataTagHitDetails) {
    if(MapUtil.isNotEmpty(dataTagHitDetails)){
      this.dataTagHitDetailsInfoList = new ArrayList<>();
      for (Entry<String, List<String>> entry : dataTagHitDetails.entrySet()) {
        DataTagHitDetailsInfo info = new DataTagHitDetailsInfo()
            .setDataTagName(entry.getKey())
            .setDataTagDistinctValueNum(CollectionUtil.size(entry.getValue()))
            .setDataTagValueList(CollectionUtil.sub(entry.getValue(),0,100));
        this.dataTagHitDetailsInfoList.add(info);
      }
    }
    return this;
  }

  @Data
  @Accessors(chain = true)
  public static class DataTagHitDetailsInfo implements Serializable{
    /**
     * 数据标签名称
     */
    private String dataTagName;
    /**
     * 对应数据标签值的去重数据量
     */
    private Integer dataTagDistinctValueNum;
    /**
     * 对应数据标签值的示例集合(最大限制100个值)
     */
    private List<String> dataTagValueList;
  }

}
