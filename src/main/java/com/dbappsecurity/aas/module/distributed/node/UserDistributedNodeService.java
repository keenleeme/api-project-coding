package com.dbappsecurity.aas.module.distributed.node;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 分布式节点表 服务类
 *
 * @author spike.wang
 * @createTime 2023/09/13 22:53:00
 */
@Service
public class UserDistributedNodeService extends ServiceImpl<UserDistributedNodeMapper, UserDistributedNode> {


  /**
   * 获取所有的审计节点的IP和名称
   *
   * @return java.util.List<com.dbappsecurity.aas.module.distributed.node.UserDistributedNode>
   * 所有的审计节点的IP和名称
   *
   * @author spike.wang
   * @date 2023/9/19 11:35
   */
  public List<UserDistributedNode> getWorkerIpNameAll() {
    QueryWrapper<UserDistributedNode> queryWrapper = new QueryWrapper<>();
    queryWrapper.select(UserDistributedNode.NODE_ID, UserDistributedNode.NODE_IP, UserDistributedNode.NODE_NAME)
        //只查询审计节点，不查询管理节点
        .eq(UserDistributedNode.NODE_TYPE, UserDistributedNode.NODE_TYPE_WORKER);

    return this.list(queryWrapper);
  }

}
