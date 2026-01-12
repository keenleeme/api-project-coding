package com.dbappsecurity.aas.module.dict.department.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationQuery;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 人员与部门组织的关联关系 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:43:00
 */
@Mapper
public interface PersonDepartmentRelationMapper extends BaseMapper<PersonDepartmentRelation> {

  /**
   * 人员与部门组织的关联关系 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/05/12 09:43:00
  */
    Page<PersonDepartmentRelationVO> findPersonDepartmentRelationPage(@Param("page") Page page, @Param("query") PersonDepartmentRelationQuery query);

}
