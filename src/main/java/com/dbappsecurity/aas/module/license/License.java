package com.dbappsecurity.aas.module.license;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * License内容
 *
 * @author spike.wang
 * @ClassName License.java
 * @createTime 2022/9/20 10:16:00
 */
@Data
@Accessors(chain = true)
public class License implements Serializable {


  /**
   * 许可是否可用
   */
  private Boolean licenseAvailable;

  /**
   * 许可不可用原因
   */
  private String licenseInvalidMessage;

  /**
   * 合同编号
   */
  private String licenseContractNumber;

  /**
   * 客户名称
   */
  private String licenseCustomName;

  /**
   * 行业
   */
  private String licenseIndustry;

  /**
   * 许可类型
   */
  private Integer licenseType;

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
  private String licenseSdkVersion;

  /**
   * 机器码
   */
  private String machineCode;

  /**
   * 单元许可列表
   */
  private List<LicenseUnit> unitLicenseList;

  /**
   * 许可中分布式设备允许的总数量（<=0则代表没有分布式功能）
   */
  private Long licenseDistributedTotalCount = 0L;

  /**
   * 许可中的智能体授权总数（<=0则代表没有恒脑联动功能）
   */
  private Long licenseDasAiCount = 0L;

  /**
   * 许可中的型号是否是恒脑一体机
   */
  private Boolean licenseModeIsAIGC = Boolean.FALSE;

  /**
   * 是否有恒脑许可
   */
  private Boolean hasHengnaoDasLicense = Boolean.FALSE;

  /**
   * 许可中的大模型审计授权是否可用
   */
  private Boolean licenseLlmAuditAvailable = Boolean.FALSE;

  /**
   * 单元许可
   */
  @Data
  public static class LicenseUnit implements Serializable {

    /**
     * 单元许可内容JSON字段名称：分布式节点总数量
     */
    public static final String DATA_NAME_DISTRIBUTED_TOTAL_COUNT = "distributedTotalCount";

    /**
     * 单元许可内容JSON字段名称：开启恒脑智能体节点数量
     */
    public static final String DATA_NAME_DAS_AI_NODE_COUNT = "dasAiNodeCount";

    /**
     * 单元许可内容JSON字段名称：大模型流量审计授权数量
     */
    public static final String DATA_NAME_LLM_AUDIT = "llmAudit";

    /**
     * 单元许可ID
     */
    private String licenseUnitId;

    /**
     * 单元许可数量
     */
    private Integer licenseUnitCount;

    /**
     * 单元许可正文
     */
    private String licenseUnitData;

    /**
     * 单元许可名称
     */
    private String licenseUnitName;

    /**
     * 归属产品的ID
     */
    private String productId;

    /**
     * 单元许可开始时间
     */
    private LocalDateTime licenseUnitStartTime;

    /**
     * 单元许可结束时间
     */
    private LocalDateTime licenseUnitEndTime;


    /**
     * 单元许可是否过期。过期标准：开始时间未到，或结束时间已过。（时间相等的情况下认为没有过期）
     *
     * @param now 当前时间
     *
     * @return boolean true - 当前单元许可没有过期，false - 当前单元许可已过期
     *
     * @author spike.wang
     * @date 2023/11/21 17:01
     */
    public boolean notExpired(LocalDateTime now) {
      //开始时间是否到达。判断标准：没有开始时间的情况下，认为开始时间已到达。开始时间小于当前时间，认为开始时间已到达
      boolean startTimeExceed = this.licenseUnitStartTime == null || (!this.licenseUnitStartTime.isAfter(now));
      //结束时间是否到达。判断标准：没有结束时间的情况下，认为结束时间永不到达。结束时间小于当前时间，认为结束时间已到达
      boolean endTimeExceed = this.licenseUnitEndTime != null && (this.licenseUnitEndTime.isBefore(now));

      //是否过期的判断标准：开始时间已到达，结束时间没有到达
      return startTimeExceed && !endTimeExceed;
    }

  }

}
