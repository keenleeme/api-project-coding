package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 数据出域安全监测实体类
 *
 * @author zhen.li
 * @ClassName DataOutSecurityMonitor.java
 * @createTime 2023/6/13 15:48:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class DataOutSecurityMonitor implements Serializable {

  private static final long serialVersionUID = -2748631541456290448L;

  /**
   * dataOutTotal : 10
   * dataOutFlow : 1024
   * personDataOut : {"dataOutPersonTotal":"100","personTotal":"100","personSensitive":[{"labelName":"姓名","num":"100"}]}
   * dataOutArea : [{"country":"美国","province":"","city":"","dataOutTotal":"100","dataOutFlow":"1024"}]
   * outDataSensitive : [{"labelName":"姓名","num":"100"}]
   * dataOutProtocol : [{"protocolType":"API","num":"100"}]
   * scheduledTime : 2023-05-31 00:00:01
   */

  /**
   *数据出域请求次数
   */
  private String dataOutTotal;
  /**
   *出域流量
   */
  private String dataOutFlow;
  /**
   * 个人信息出域
   */
  private PersonDataOutBean personDataOut;
  /**
   * 数据跨域传输
   */
  private List<DataOutAreaBean> dataOutArea;
  /**
   * 敏感信息出域情况
   */
  private List<OutDataSensitiveBean> outDataSensitive;
  /**
   * 数据出域协议
   */
  private List<DataOutProtocolBean> dataOutProtocol;
  /**
   * 聚合时间
   */
  private String scheduledTime;

}
