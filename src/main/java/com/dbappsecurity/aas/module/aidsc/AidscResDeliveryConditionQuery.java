package com.dbappsecurity.aas.module.aidsc;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Aidsc资源外送查询条件实体类
 *
 * @author stream.shen
 * @ClassName AidscResDeliveryConditionQuery.java
 * @createTime 2025/8/18 15:21:00
 */
@Data
@Accessors(chain = true)
public class AidscResDeliveryConditionQuery {

  /**
   * 应用主键ID集合
   */
  private List<String> appIds;

  /**
   * 外送版本号
   */
  private String version;

  /**
   * kafka主题
   */
  private String topic;

}
