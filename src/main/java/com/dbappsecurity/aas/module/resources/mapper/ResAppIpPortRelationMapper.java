package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 *
 * 应应用映射ip和port关联关系 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/06/29 21:04:00
 */
@Mapper
public interface ResAppIpPortRelationMapper extends BaseMapper<ResAppIpPortRelation> {
  
  /**
   * 批量插入应用IP端口关联关系，忽略冲突
   *
   * @param relations 应用IP端口关联关系列表
   * 
   * @author stream.shen
   * @date 2025/7/7 16:05
   */
  void insertBatchOnConflictDoNothing(@Param("relations") List<ResAppIpPortRelation> relations);

  /**
   * 流式查询应用IP端口 应用主键ID关联关系
   *
   * @param ipPorts	IP端口集合
   * @param resultHandler	流式处理结果集处理器
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/18 16:27
  */
  void listResAppIpPortRelationStreaming(@Param("ipPorts") Collection<String> ipPorts,ResultHandler<ResAppIpPortRelation> resultHandler);
}
