package com.dbappsecurity.aas.module.resources.entity;

import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API资源数据标签命中记录统计业务类
 *
 * @author zhen.li
 * @ClassName ResApiDataTagHitLogStatisticsBO.java
 * @createTime 2025/11/12 15:54:00
 */
@Data
@Accessors(chain = true)
public class ResApiDataTagHitLogStatisticsBO {

  /**
   * API资源ID
   */
  private Long apiId;

  /**
   * 数据库已存在的数据标签命中记录详情
   */
  private String existedDataTagHitDetail;

  /**
   * CK数据库聚合的数据标签命中记录详情
   */
  private Map<String, List<String>> aggDataTagHitDetails;

}
