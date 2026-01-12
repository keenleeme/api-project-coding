package com.dbappsecurity.aas.module.risk.behavior.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 *  二次封装链路图 链路关系实体类
 *
 * @author stream.shen
 * @ClassName SecondaryPackagingRelation.java
 * @createTime 2023/4/14 11:52:00
 */
@Data
@Accessors(chain = true)
public class SecondaryPackagingRelation {
  /**
   *  链路关系集合
   */
  private List<SecondaryPackagingVO> secondaryPackagingRelationList;
}
