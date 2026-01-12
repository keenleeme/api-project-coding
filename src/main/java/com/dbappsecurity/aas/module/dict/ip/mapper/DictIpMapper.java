package com.dbappsecurity.aas.module.dict.ip.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpQuery;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * IP字典 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/05/10 14:46:00
 */
@Mapper
public interface DictIpMapper extends BaseMapper<DictIp> {

  /**
   * IP字典 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen
   * @date 2022/05/10 14:46:00
  */
    Page<DictIpVO> findDictIpPage(@Param("page") Page page, @Param("query") DictIpQuery query);

    /**
     * 根据IP字典主键ID获取IP字典名称
     *
     * <br>
     * 需要保证入参的ipDictId和返回的网段名称保持顺序对应
     * 例如 入参为 343,111,1005005000000000001，数据库中存在 111和1005005000000000001，对应网段名称分别为测试网段和局域网；
     * 则返回的网段名称应该为 ,测试网段,局域网；
     *
     * @param ipDictId IP字典主键ID
     * @return java.lang.String
     * @author zhen.li
     * @date 2022/11/24 18:56
    */
    String findIpDictNameByIpDictId(@Param("ipDictId") String ipDictId);

    /**
     * 查询API类型打标规则同安全域的关联关系
     *
     * @param ids	需要删除的安全域主键ID集合
     * @return java.util.List<java.lang.String>
     * @throws
     * @author stream.shen
     * @date 2024/6/14 10:19
    */
  List<String> checkDependenciesBetweenApiTypeMarkRuleAndDictIp(@Param("ids") Collection<Long> ids);

  /**
   * 查询脆弱性风险策略同安全域的关联关系
   *
   * @param ids	需要删除的安全域主键ID集合
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/6/14 10:19
   */
  List<String> checkDependenciesFragilityPolicyBetweenAndDictIp(@Param("ids") Collection<Long> ids);

  /**
   * 查询行为风险策略同安全域的关联关系
   *
   * @param ids	需要删除的安全域主键ID集合
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/6/14 11:25
  */
  List<String> checkDependenciesBehaviorPolicyBetweenAndDictIp(@Param("ids")Collection<Long> ids);
}
