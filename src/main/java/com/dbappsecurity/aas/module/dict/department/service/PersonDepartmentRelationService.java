package com.dbappsecurity.aas.module.dict.department.service;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationBO;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationQuery;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationVO;
import com.dbappsecurity.aas.module.dict.department.mapper.PersonDepartmentRelationMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 *
 * 人员与部门组织的关联关系 服务类
 *
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:43:00
 */
@Service
public class PersonDepartmentRelationService extends ServiceImpl<PersonDepartmentRelationMapper, PersonDepartmentRelation> {

    /**
     * 新增人员与部门组织的关联关系
     *
     * @param personDepartmentRelation 新增人员与部门组织的关联关系实体对象
     * @return com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation
     * @throws
     * @author stream.shen

     * @date 2022/5/27 10:27

     */
    public PersonDepartmentRelationBO addPersonDepartmentRelation(PersonDepartmentRelationBO personDepartmentRelation){
      this.baseMapper.insert(personDepartmentRelation);
      return personDepartmentRelation;
    }

    /**
     * 修改人员与部门组织的关联关系
     *
     * @param personDepartmentRelation 修改人员与部门组织的关联关系实体对象
     * @return com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation
     * @throws
     * @author stream.shen

     * @date 2022/5/27 10:27

     */
    @Transactional(rollbackFor = Exception.class)
    public PersonDepartmentRelationBO updatePersonDepartmentRelation(PersonDepartmentRelationBO personDepartmentRelation){
      this.updateById(personDepartmentRelation);
      return personDepartmentRelation;
    }

    /**
     * 查询人员与部门组织的关联关系列表
     *
     * @param personDepartmentRelation 人员与部门组织的关联关系查询条件对象
     * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationVO>
     * @throws
     * @author stream.shen

     * @date 2022/5/27 10:27

     */
    public Pages<PersonDepartmentRelationVO> getPersonDepartmentRelationPages(PersonDepartmentRelationQuery personDepartmentRelation){
      Page<PersonDepartmentRelationVO> page = this.baseMapper.findPersonDepartmentRelationPage(personDepartmentRelation.getPages().toMpPage(), personDepartmentRelation);
      return Pages.fromMpPage(page);
    }

    /**
     * 获取单个人员与部门组织的关联关系
     *
     * @param personDepartmentRelationId 人员与部门组织的关联关系ID
     * @return com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationVO
     * @author stream.shen

     * @date 2022/5/27 10:27

     */
    public PersonDepartmentRelationVO getPersonDepartmentRelation(Long personDepartmentRelationId) {
        PersonDepartmentRelationVO personDepartmentRelationVO = new PersonDepartmentRelationVO();
        PersonDepartmentRelation personDepartmentRelation = this.getById(personDepartmentRelationId);
        if (ObjectUtil.isNotNull(personDepartmentRelation)) {
          BeanUtils.copyProperties(personDepartmentRelation, personDepartmentRelationVO);
        }else {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR,"1");
        }
      return personDepartmentRelationVO;
    }

    /**
     * 删除人员与部门组织的关联关系
     *
     * @param personDepartmentRelationId 人员与部门组织的关联关系ID，多个ID之间用逗号(,)间隔
     * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelationVO>
     * @author stream.shen

     * @date 2022/5/27 10:27

     */
    public ArrayList<PersonDepartmentRelationVO> delete(Collection<Long> personDepartmentRelationId) {
      List<PersonDepartmentRelation> personDepartmentRelationList = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(PersonDepartmentRelation::getDepartmentId, personDepartmentRelationId)
        .list();
      ArrayList<PersonDepartmentRelationVO> voList = personDepartmentRelationList.stream()
                .map(o->{
                    PersonDepartmentRelationVO vo = new PersonDepartmentRelationVO();
                    BeanUtils.copyProperties(o, vo);
                    return vo;
                }).collect(Collectors.toCollection(ArrayList::new));
      this.baseMapper.deleteByIds(personDepartmentRelationList);
      return voList;
    }

}
