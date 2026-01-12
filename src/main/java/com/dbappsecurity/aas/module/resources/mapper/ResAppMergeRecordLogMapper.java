package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeRecordLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 应用合并记录 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2025/07/14 17:36:00
 */
@Mapper
public interface ResAppMergeRecordLogMapper extends BaseMapper<ResAppMergeRecordLog> {

  /**
   * 获取当前时间几小时前的应用合并记录
   *
   * @param hours	小时数量
   * @return java.util.List<com.dbappsecurity.aas.event.ResAppMergeEvent>
   * @throws
   * @author stream.shen
   * @date 2025/12/8 19:54
  */
  List<ResAppMergeEvent> findMergeEventList(@Param("hours") int hours);

  /**
   * 循环递归查询appId中所有被合并的应用主键集合
   *
   * @param appIds	被合并后的应用主键ID集合
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2025/8/8 16:16
   */
  List<String> findMergeAppIds(@Param("appIds") String appIds);

  /**
   * 循环递归查询appId中所有被合并的应用主键集合(在ck中查询pg中数据)
   *
   * @param appId	被合并后的应用主键ID
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2025/8/12 17:37
   */
  @DS("clickhouse")
  List<String> findMergeAppIdsFromCK(@Param("appId") String appId);

  /**
   * 根据应用主键集合获取最终被合并后的应用主键集合(指挥返回被合并后的最终主键id，如果应用没有被合并过则不会返回主键id)
   *
   * @param appIds	应用主键ID集合
   * @return java.util.List<java.lang.String> 存在返回空集合的情况
   * @throws
   * @author stream.shen
   * @date 2025/12/5 15:53
  */
  List<String> findFinalMergeAppIds(@Param("appIds") List<String> appIds);

}
