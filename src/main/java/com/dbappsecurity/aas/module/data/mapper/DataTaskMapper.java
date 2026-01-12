package com.dbappsecurity.aas.module.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 数据维护任务 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@Mapper
public interface DataTaskMapper extends BaseMapper<DataTask> {


  /**
   * 删除旧的数据维护任务
   *
   * @param dataTaskMaxCount 数据维护任务最大保留数量
   *
   * @return long 数据维护任务删除的条数
   *
   * @author spike.wang
   * @date 2022/8/8 15:09
   */
  long deleteOldTask(@Param("dataTaskMaxCount") long dataTaskMaxCount);
}
