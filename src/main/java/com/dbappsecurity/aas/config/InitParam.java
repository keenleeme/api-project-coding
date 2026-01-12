package com.dbappsecurity.aas.config;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.PrimitiveArrayUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.nio.charset.StandardCharsets;
import lombok.Data;

/**
 * 当前节点各种系统级参数文件，文件路径：/initParam.json
 *
 * @author spike.wang
 * @ClassName InitParam.java
 * @createTime 2023/9/5 15:22:00
 */
@Data
public class InitParam {

  /**
   * 节点类型：管理中心
   */
  public static final Integer NODE_TYPE_MANAGER = 1;

  /**
   * 节点类型：探测器节点
   */
  public static final Integer NODE_TYPE_WORKER = 2;


  /**
   * 当前节点配置信息
   */
  private ClusterInfo clusterInfo;

  /**
   * 集群节点配置信息
   */
  @Data
  public static class ClusterInfo {

    /**
     * 节点ID
     */
    private String nodeId;

    /**
     * 节点IP
     */
    private String nodeIp;

    /**
     * 节点类型
     */
    private Integer nodeType;

    /**
     * 管理中心ID
     */
    private String managerId;

    /**
     * 管理中心IP
     */
    private String managerIp;

    /**
     * 集群ID
     */
    private String clusterId;

    /**
     * 集群通信密钥
     */
    private String clusterSecret;

  }

  /**
   * 当前节点的角色
   */
  public enum NodeRole {

    /**
     * 节点角色：无。即单机场景
     */
    NONE,

    /**
     * 节点角色：管理中心
     */
    MANAGER,

    /**
     * 节点角色：审计节点
     */
    WORKER

  }


  /**
   * 从当前机器环境获取节点配置实例。通过读取磁盘上的json文件来实现。
   *
   * @return com.dbappsecurity.aas.config.InitParam 从当前节点中获取到的配置参数实例
   *
   * @author spike.wang
   * @date 2023/9/14 19:56
   */
  public static InitParam getInstance() {
    AppConfig appConfig = AppConfig.getInstance();
    DistributedSystemConfig distributedSystem = appConfig.getDistributedSystem();
    String currentNodeParamPath = distributedSystem.getCurrentNodeParamPath();
    String paramFileContent;
    if (FileUtil.isFile(currentNodeParamPath)) {
      paramFileContent = FileUtil.readUtf8String(currentNodeParamPath);
    } else {
      paramFileContent = "{}";
    }

    return JacksonUtil.readJsonString(paramFileContent, InitParam.class);
  }

  /**
   * 获取当前集群通信密钥的sm4的部分。通过截取通信密钥的前16位实现
   *
   * @return byte[] 当前集群通信密钥的sm4的部分
   *
   * @author spike.wang
   * @date 2023/9/14 20:02
   */
  public byte[] getSm4Key() {
    if (this.clusterInfo == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前节点非分布式环境");
    }
    String clusterSecret = this.clusterInfo.getClusterSecret();

    //最简单，取字符串的bytes的前16位当做sm4的key即可。如果不足16位则自动补零
    byte[] secretBytes = CharSequenceUtil.bytes(clusterSecret, StandardCharsets.UTF_8);

    return PrimitiveArrayUtil.resize(secretBytes, 16);
  }

  /**
   * 当前环境是否是分布式环境
   *
   * @return boolean true - 当前环境是分布式环境，false - 当前环境不是分布式环境
   *
   * @author spike.wang
   * @date 2023/9/21 15:38
   */
  public boolean isCluster() {
    return this.clusterInfo != null;
  }

  /**
   * 获取当前节点的角色，可能为单机、管理中心、审计节点
   *
   * @return com.dbappsecurity.aas.config.InitParam.NodeRole 当前节点角色，可能为单机、管理中心、审计节点
   *
   * @author spike.wang
   * @date 2023/9/21 16:04
   */
  public NodeRole getNodeRole() {
    if (!isCluster()) {
      return NodeRole.NONE;
    }

    Integer nodeType = this.clusterInfo.getNodeType();
    if (NODE_TYPE_MANAGER.equals(nodeType)) {
      return NodeRole.MANAGER;
    } else if (NODE_TYPE_WORKER.equals(nodeType)) {
      return NodeRole.WORKER;
    } else {
      return NodeRole.NONE;
    }
  }


}
