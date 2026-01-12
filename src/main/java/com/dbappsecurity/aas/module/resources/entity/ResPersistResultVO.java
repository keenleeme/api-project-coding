package com.dbappsecurity.aas.module.resources.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 资源缓存手动入库结果对象
 *
 * @author spike.wang
 * @ClassName ResPersistResultVO.java
 * @createTime 2024/2/1 13:45:00
 */
@Data
@Accessors(chain = true)
public class ResPersistResultVO implements Serializable {

  /**
   * 资源持久化是否已开始
   */
  private Boolean resPersistStart;

  /**
   * 资源持久化未开始的原因。如果已开始，则为空
   */
  private String resPersistDescription;

  /**
   * 资源预计入库数量
   */
  private Integer resPersistEstimatedCount;

}
