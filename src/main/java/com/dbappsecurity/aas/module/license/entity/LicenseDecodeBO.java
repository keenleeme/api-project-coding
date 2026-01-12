package com.dbappsecurity.aas.module.license.entity;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 许可内容解析结果对象
 *
 * @author spike.wang
 * @ClassName LicenseDecodeBO.java
 * @createTime 2022/9/20 16:15:00
 */
@Data
public class LicenseDecodeBO {

  /**
   * 合同编号
   */
  private String contractNumber;

  /**
   * 客户名称
   */
  private String customName;

  /**
   * 行业
   */
  private String industry;

  /**
   * 许可类型
   */
  private int licenseType;

  /**
   * 首次激活时间
   */
  private LocalDateTime firstActiveDate;

  /**
   * 产品过保时间
   */
  private LocalDateTime productExpireTime;

  /**
   * 产品使用时间
   */
  private LocalDateTime productLiveTime;

  /**
   * 产品名称
   */
  private String productName;

  /**
   * 产品型号
   */
  private String productModel;

  /**
   * 产品识别码
   */
  private String productSN;

  /**
   * SDK的版本
   */
  private String sdkVersion;

  /**
   * 机器码
   */
  private String machineCode;

  /**
   * 单元许可
   */
  private List<LicenseDecodeUnitBO> unitLicenseList;

  /**
   * 单元许可解码之后的原始对象
   */
  @Data
  public static class LicenseDecodeUnitBO {

    /**
     * 单元许可ID
     */
    private String unitId;

    /**
     * 单元许可数量
     */
    private Integer count;

    /**
     * 单元许可正文
     */
    private String data;

    /**
     * 单元许可名称
     */
    private String unitName;

    /**
     * 归属产品的ID
     */
    private String productId;

    /**
     * 单元许可开始时间
     */
    private LocalDateTime startTime;

    /**
     * 单元许可结束时间
     */
    private LocalDateTime endTime;

  }

}
