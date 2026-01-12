package com.dbappsecurity.aas.module.search.condition.mapper;

import com.dbappsecurity.aas.module.search.condition.entity.SearchCondition;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 视图查询 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/03/04 19:27:00
 */
@Mapper
public interface SearchConditionMapper extends BaseMapper<SearchCondition> {

  List<SearchCondition> findSearchConditionByFields(@Param("fieldName") String fieldName,
      @Param("fieldValue") String fieldValue);

}
