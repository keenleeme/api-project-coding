package com.dbappsecurity.aas.module.dict.department.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartment;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 部门组织字典 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:43:00
 */
@Mapper
public interface DictDepartmentMapper extends BaseMapper<DictDepartment> {

  /**
   * 部门组织字典 全部查询
   *
   * @author stream.shen
   * @date 2022/05/12 09:43:00
   */
  List<DictDepartmentVO> findDictDepartmentAllList();


  /**
   * 根据单位组织主键ID 向上/向下 查询所有级联的单位组织 (无序，去重)
   *
   * @param upDown 向上(up)/向下(down) 标识，默认情况下为向下(down)
   * @param idList 单位组织主键ID集合
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author stream.shen
   * @date 2022/5/12 15:56
   */
  ArrayList<DictDepartment> findUpDownList(@Param("upDown") String upDown, @Param("idList") Collection<String> idList);


  /**
   * 根据单位主键 向上 查询构造所有级联的单位组织
   * <br> 用/分隔级联 用,分隔不同单位主键的级联路径
   *
   * 注意：这里只做了向上溯源，向下溯源存在多条路径目前需求不要求
   *
   * @param idList 单位组织主键ID集合
   *
   * @return java.lang.String 上级单位组织路径字符串
   *
   * @author stream.shen
   * @date 2022/5/13 11:12
   */
  String getUpPath(@Param("idList") Collection<String> idList);

  /**
   * 查询包含账号的部门列表
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author zhen.li
   * @date 2023/5/31 16:40
  */
  ArrayList<DictDepartment> findDictDepartmentsRelatedResAccount();

  /**
   * 根据指定部门找到关联账号内容集合
   *
   * @param idList @Param("idList") Collection<String> idList
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/5/31 17:27
  */
  ArrayList<String> findResAccountValueListByDictDepartmentIds(@Param("idList") List<String> idList);

}
