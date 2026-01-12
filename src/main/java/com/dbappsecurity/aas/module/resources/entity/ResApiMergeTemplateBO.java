package com.dbappsecurity.aas.module.resources.entity;

import java.util.concurrent.atomic.AtomicLong;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API合并业务类
 *
 * @author zhen.li
 * @ClassName ResApiMergeTemplateBO.java
 * @createTime 2023/7/3 11:02:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResApiMergeTemplateBO extends ResApiMergeTemplate {

  private static final long serialVersionUID = 2491883925833745325L;

  /**
   * 当前模板匹配的API数量记录
   */
  public AtomicLong apiMergeCount = new AtomicLong(1);

  public long incrementApiMergeCount() {
    return this.apiMergeCount.incrementAndGet();
  }

}
