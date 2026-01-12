package com.dbappsecurity.aas.module.distributed.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 分布式节点表
 *
 * @author spike.wang
 * @createTime 2023/09/13 22:53:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("user_distributed_node")
public class UserDistributedNode extends Model<UserDistributedNode> {

  private static final long serialVersionUID = 1L;

  /**
   * 节点ID
   */
  @TableId(value = "node_id", type = IdType.AUTO)
  private Long nodeId;

  /**
   * 节点名称
   */
  @TableField("node_name")
  private String nodeName;

  /**
   * 节点IP
   */
  @TableField("node_ip")
  private String nodeIp;

  /**
   * 节点类型 1：管理节点;2：探测器节点;3、备用管理节点
   */
  @TableField("node_type")
  private Integer nodeType;

  /**
   * 节点配置
   */
  @TableField("node_config")
  private String nodeConfig;

  /**
   * 节点通讯密钥配置
   */
  @TableField("node_aksk")
  private String nodeAksk;

  /**
   * 创建时间
   */
  @TableField("created_at")
  private Long createdAt;


  public static final String NODE_ID = "node_id";

  public static final String NODE_NAME = "node_name";

  public static final String NODE_IP = "node_ip";

  public static final String NODE_TYPE = "node_type";

  public static final String NODE_CONFIG = "node_config";

  public static final String NODE_AKSK = "node_aksk";

  public static final String CREATED_AT = "created_at";

  /**
   * 节点类型：管理中心
   */
  public static final Integer NODE_TYPE_MANAGER = 1;

  /**
   * 节点类型：探测器节点
   */
  public static final Integer NODE_TYPE_WORKER = 2;


  @Override
  public Serializable pkVal() {
    return this.nodeId;
  }

}
