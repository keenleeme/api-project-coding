package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationChildVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 应用哈希值与应用ID的管理关系表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@Mapper
public interface ResAppHashKeyRelationMapper extends BaseMapper<ResAppHashKeyRelation> {

  List<ResAppHashKeyRelationVO> findResAppHashKeyRelationList(@Param("minHashKey") Long minId, @Param("pageSize") Integer pageSize);

  List<ResAppHashKeyRelationVO> findResAppHashKeyRelationWithSrcAppList(@Param("minHashKey") Long minId, @Param("pageSize") Integer pageSize);

  Long findResAppHashKeyRelationCount();

  List<ResAppHashKeyRelationChildVO> findResAppChildAppList(@Param("hashKey") Long hashKey);

  /**
   * 清空表
   */
  int truncateResAppHashKeyRelation();
  /**
   * 批量插入应用哈希值关系数据，遇到冲突时忽略
   * 使用 INSERT INTO ON CONFLICT (app_id, hash_key) DO NOTHING 语法实现
   *
   * @param relationList 待插入的应用哈希值关系列表
   * @return 实际插入的记录数
   */
  int batchInsertOnConflictDoNothing(@Param("relationList") List<ResAppHashKeyRelation> relationList);

}
