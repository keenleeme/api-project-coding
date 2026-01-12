package com.dbappsecurity.aas.module.asset.group.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupQuery;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 资产分组表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/07/11 16:55:00
 */
@Mapper
public interface AssetGroupMapper extends BaseMapper<AssetGroup> {

  /**
   * 查询资产分组列表
   *
   * @param page  分页查询条件对象
   * @param query 资产分组查询对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>
   *
   * @author zhen.li
   * @date 2024/7/11 19:28
   */
  Page<AssetGroupVO> findAssetGroupList(@Param("page") Page<AssetGroupVO> page, @Param("query") AssetGroupQuery query);

  /**
   * 获取用户授权资产范围
   *
   * @param userId	用户主键ID
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/7/12 14:38
   */
   List<String> getAuthAppIdList(@Param("userId") String userId);

  /**
   * 获取用户授权资产范围
   *
   * @param userId	用户主键ID
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2025/8/6 16:17
   */
  @DS("clickhouse")
  List<String> getAuthAppIdListInCk(@Param("userId") String userId);

  /**
   * 获取用户授权资产范围
   *
   * @param userId 用户主键ID
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/7/12 14:38
   */
  @DS("clickhouse")
   List<String> getAuthAppIpPortList(String userId);

   /**
    * 根据用户ID获取资产授权类型
    *
    * @param userId	用户主键ID
    * @return java.lang.String
    *
    * @author zhen.li
    * @date 2024/7/16 15:30
   */
   @DS("postgres")
   String getAssetAuthorityTypeByUserIdFromPg(@Param("userId") String userId);


  /**
   * 根据用户ID获取资产授权类型
   *
   * @param userId	用户主键ID
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/7/16 15:30
   */
  @DS("clickhouse")
  String getAssetAuthorityTypeByUserIdFromCk(@Param("userId") String userId);

}
