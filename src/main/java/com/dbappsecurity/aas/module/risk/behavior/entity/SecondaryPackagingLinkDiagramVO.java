package com.dbappsecurity.aas.module.risk.behavior.entity;

import com.fasterxml.jackson.annotation.JsonRawValue;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 链路图视图类
 *
 * @author stream.shen
 * @ClassName LinkDiagramVO.java
 * @createTime 2023/3/21 10:37:00
 */
@Data
@Accessors(chain = true)
public class SecondaryPackagingLinkDiagramVO implements Serializable {
  /**
   * 连线集合
   */
  private List<SecondaryPackagingLink> secondaryPackagingLinkList;

  /**
   * 节点集合
   */
  private List<SecondaryPackagingNode> secondaryPackagingNodeList;

  @Data
  @Accessors(chain = true)
  public static class SecondaryPackagingLink {
    /**
     * 连线起始节点唯一标识
     */
    private String sourceNodeId;

    /**
     * 连线结束节点唯一标识
     */
    private String targetNodeId;

    /**
     * 连线信息
     */
    @JsonRawValue
    private String secondaryPackingLinkInfo;
  }

  @Data
  @Accessors(chain = true)
  public static class SecondaryPackagingNode {
    /**
     * 节点唯一标识
     */
    private String nodeId;

    /**
     * 节点信息
     */
    @JsonRawValue
    private String secondaryPackingNodeInfo;
  }
}
