package com.dbappsecurity.aas.module.system.filterRule.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleForResourceBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleQuery;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/09/02 09:37:00
 */
@Mapper
public interface FilterRuleMapper extends BaseMapper<FilterRule> {

  Page<FilterRuleVO> findFilterRulePages(@Param("page") Page page, @Param("query") FilterRuleQuery query);

  void updateFilterRuleStatus(@Param("filterRuleId") String filterRuleId, @Param("filterRuleStatus") Integer filterRuleStatus);

  List<FilterRuleForResourceBO> findWhiteFilterRuleList();

  /**
   * 当切换到DataEye版本之后，更新过滤规则状态
   *
   * @author zhen.li
   * @date 2023/6/28 10:04
  */
  int updateFilterRuleWhenSwitchDataEyeVersion();

}
