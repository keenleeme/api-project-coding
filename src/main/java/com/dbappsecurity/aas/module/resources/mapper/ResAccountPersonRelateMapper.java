package com.dbappsecurity.aas.module.resources.mapper;

import com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账号与人员信息关系 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Mapper
public interface ResAccountPersonRelateMapper extends BaseMapper<ResAccountPersonRelate> {

  List<ResAccountPersonRelate> generateResAccountPerson(@Param("personIds") List<String> personIds);

  /**
   * 根据账号ID生成这些账号与人员的关联关系对象
   *
   * @param accountIds 账号ID列表
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate> 生成的账号人员关系列表
   *
   * @author spike.wang
   * @date 2024/3/22 17:32
   */
  List<ResAccountPersonRelate> generateResAccountPersonByAccountIds(@Param("accountIds") List<Long> accountIds);

  /**
   * 插入账号资源与人员的关联关系，忽略冲突
   *
   * @param accountPersonRelates 账号资源与人员的关联关系列表
   *
   * @return 插入成功的行数
   *
   * @author spike.wang
   * @date 2024/3/22 17:23
   */
  int insertResAccountPersonIgnoreConflict(
      @Param("accountPersonRelates") List<ResAccountPersonRelate> accountPersonRelates);
}
