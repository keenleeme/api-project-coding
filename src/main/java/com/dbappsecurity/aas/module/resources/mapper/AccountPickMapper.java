package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickVO;
import com.dbappsecurity.aas.module.resources.entity.AccountPick;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.AccountPickQuery;
import com.dbappsecurity.aas.module.resources.entity.AccountPickUpdateBO;
import com.dbappsecurity.aas.module.resources.entity.AccountPickVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账号提取配置 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Mapper
public interface AccountPickMapper extends BaseMapper<AccountPick> {

  /**
   * 账号提取配置 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   * @author zhen.li
   * @date 2022/8/25 17:11
   */
  Page<AccountPickVO> findAccountPickPage(@Param("page") Page page, @Param("query") AccountPickQuery query);

  /**
   * 账号提取配置 不分页查询
   *
   * @param query 查询条件对象
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.AccountPickVO>
   * @author zhen.li
   * @date 2022/8/26 14:17
   */
  List<AccountPickVO> findAccountPickList(@Param("query") AccountPickUpdateBO query);

  /**
   * 查询使能的账号提取配置 下发给后端
   *
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickVO>
   * @throws
   * @author stream.shen
   * @date 2023/8/28 15:09
  */
  List<AllAccountPickVO> getAllEnableAccountPickDispatch();

  /**
   * 根据api_id集合批量修改api_id
   *
   * @param apiId  要修改成为的api_id
   * @param apiIds 要修改的api_id集合
   *
   * @return java.lang.Long 修改数量
   *
   * @author stream.shen
   * @date 2022/8/26 15:51
   */
  Long updateApiIdByIds(@Param("apiId") String apiId, @Param("apiIds") List<String> apiIds);

}
