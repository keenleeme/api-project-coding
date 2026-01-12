package com.dbappsecurity.aas.common;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 列表分步查询业务类
 *
 * @author zhen.li
 * @ClassName SubstepQuery.java
 * @createTime 2023/7/25 15:53:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SubstepQuery extends UserAuthAssetQuery {

  /**
   * 是否开启分布查询
   */
  private Boolean substepQuery = false;

  /**
   * 是否开启关联查询
   */
  private Boolean relatedQuery = false;

  /**
   * 列表指定字段查询
   */
  @CommaStr2List
  private List<String> targetFields;

}
