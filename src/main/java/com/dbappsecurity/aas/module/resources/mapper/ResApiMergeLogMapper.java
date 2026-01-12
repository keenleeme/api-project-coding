package com.dbappsecurity.aas.module.resources.mapper;

import com.dbappsecurity.aas.event.ResApiMergeEvent;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * API合并日志记录表 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2023/07/03 09:45:00
 */
@Mapper
public interface ResApiMergeLogMapper extends BaseMapper<ResApiMergeLog> {

  List<String> findMergedApiIdList(@Param("apiIds") String apiIds);

  /**
   * 获取当前时间几小时前的API合并记录
   *
   * @param hours	小时数量
   * @return java.util.List<com.dbappsecurity.aas.event.ResApiMergeEvent>
   * @throws
   * @author stream.shen
   * @date 2025/12/8 20:41
  */
  List<ResApiMergeEvent> findMergeEventList(@Param("hours") int hours);

}
