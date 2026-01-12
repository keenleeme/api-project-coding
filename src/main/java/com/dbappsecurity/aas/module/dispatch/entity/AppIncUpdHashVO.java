package com.dbappsecurity.aas.module.dispatch.entity;

import java.util.List;
import lombok.Data;

/**
 * 增量更新应用资源hash树视图类
 *
 * @author stream.shen
 * @ClassName AppIncUpdHashVO.java
 * @createTime 2025/7/9 18:48:00
 */
@Data
public class AppIncUpdHashVO {

  /**
   * 需要更新应用主键ID的hashKey集合
   */
  private List<String> oldApplicationHashKey;

  /**
   * 需要删除的应用标识集合
   * <br>
   * 拆分来源应用HashKey::应用URL前缀
   */
  private List<String> deleteApplications;

  /**
   * 新生成应用主键ID
   */
  private String newApplicationId;

}
