package com.dbappsecurity.aas.module.policy.behavior.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorQuery;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 行为风险策略表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/12/21 17:11:00
 */
@Mapper
public interface PolicyBehaviorMapper extends BaseMapper<PolicyBehavior> {

  /**
   * 行为风险策略表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/12/21 17:11:00
  */
  Page<PolicyBehaviorVO> findPolicyBehaviorPage(@Param("page") Page page, @Param("query") PolicyBehaviorQuery query);

  /**
   * 查询配置了例外规则的行为风险策略集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   * @author zhen.li
   * @date 2023/4/6 9:19
  */
  List<PolicyBehaviorVO> findPolicyBehaviorWithIgnoreRule();

  /**
   * 查询配置了指定API规则的行为风险策略集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   * @author zhen.li
   * @date 2023/4/25 16:33
  */
  List<PolicyBehaviorVO> findPolicyBehaviorWithApiRule();

  /**
   * 查询配置指定部门的行为风险策略
   *
   * @return java.util.List<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   *
   * @author zhen.li
   * @date 2023/6/1 13:43
  */
  List<PolicyBehaviorVO> findPolicyBehaviorWithDepartmentSpecify();

  /**
   * 当切换到DataEye版本之后更新行为风险策略状态
   *
   * @author zhen.li
   * @date 2023/6/28 9:59
  */
  int updatePolicyBehaviorWhenSwitchDataEyeVersion();

  /**
   * 根据部门ID集合查询关联的行为风险策略集合
   *
   * @param ids	部门ID集合
   * @return java.util.List<com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO>
   * @author zhen.li
   * @date 2024/1/17 14:54
  */
  List<PolicyBehaviorVO> findPolicyBehaviorByDictDepartmentIds(@Param("ids") String ids);

}
