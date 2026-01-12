package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 通过接口查询API审计存储的数据去重条数结果
 *
 * @author dylan.zhang1
 * @ClassName DataTagNoRepeatDataVolumeVO.java
 * @createTime 2025/11/21 14:31:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagNoRepeatDataVolumeVO implements Serializable {

  /**
   * 在线数据最小时间
   */
  private long startTime;

  /**
   * 在线数据最大时间
   */
  private long endTime;

  /**
   * 数据标签去重条数列表
   */
  private List<DataTagVolume> dataTagNoRepeatDataVolumeList;

  @Data
  public static class DataTagVolume {

    /**
     * 数据标签名称
     */
    private String dataTagName;

    /**
     * 数据标签去重条数
     */
    private Long dataTagNoRepeatNum;

}


}