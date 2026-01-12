package com.dbappsecurity.aas.module.dict.department.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartment;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentBO;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentDelDTO;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO;
import com.dbappsecurity.aas.module.dict.department.service.DictDepartmentService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 部门组织字典 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:43:00
 */
@RestController
@RequestMapping("/api/dict/department")
public class DictDepartmentController {

  /**
   * 部门组织字典 服务
   */
  private final DictDepartmentService dictDepartmentService;

  public DictDepartmentController(DictDepartmentService dictDepartmentService) {
    this.dictDepartmentService = dictDepartmentService;
  }

  /**
   * 新增部门组织字典
   *
   * @param dictDepartment 新增部门组织字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("新增部门组织字典")
  @PostMapping
  public ApiResponse<DictDepartmentBO> addDictDepartment(
      @RequestBody @Validated(CreateGroup.class) DictDepartmentBO dictDepartment) {
    return ApiResponse.success(dictDepartmentService.addDictDepartment(dictDepartment));
  }

  /**
   * 修改部门组织字典
   *
   * @param dictDepartment 修改部门组织字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("修改部门组织字典")
  @PutMapping
  public ApiResponse<DictDepartmentBO> updateDictDepartment(
      @RequestBody @Validated(UpdateGroup.class) DictDepartmentBO dictDepartment) {
    return ApiResponse.success(dictDepartmentService.updateDictDepartment(dictDepartment));
  }

  /**
   * 查询全部部门组织字典列表
   *
   * @param
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO>>
   * @throws
   * @author stream.shen
   * @date 2022/7/6 16:03
  */
  @ApiLog("查询全部部门组织字典列表")
  @GetMapping("/all")
  public ApiResponse<Pages<DictDepartmentVO>> getDictDepartmentAllList() {
    return ApiResponse.success(dictDepartmentService.getDictDepartmentAllList());
  }

  /**
   * 获取单个部门组织字典
   *
   * @param departmentId 部门组织字典ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("获取单个部门组织字典")
  @GetMapping("/{departmentId}")
  public ApiResponse<DictDepartmentVO> getDictDepartment(@PathVariable Long departmentId) {
    return ApiResponse.success(dictDepartmentService.getDictDepartment(departmentId));
  }

  /**
   * 删除部门组织字典
   *
   * @param dto 部门组织字典ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("删除部门组织字典")
  @DeleteMapping
  public ApiResponse<ArrayList<DictDepartment>> delete(@RequestBody DictDepartmentDelDTO dto) {
    return ApiResponse.success(dictDepartmentService.delete(dto.getDepartmentId()));
  }

  /**
   * 查询包含账号的部门列表
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>>
   *
   * @author zhen.li
   * @date 2023/5/31 15:52
  */
  @ApiLog("查询包含账号的部门列表")
  @GetMapping("/relatedResAccount")
  public ApiResponse<ArrayList<DictDepartment>> getDictDepartmentsRelatedResAccount() {
    return ApiResponse.success(dictDepartmentService.getDictDepartmentsRelatedResAccount());
  }

  /**
   * 根据指定部门找到关联账号内容集合
   *
   * @param departmentId 部门组织字典ID
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   *
   * @author zhen.li
   * @date 2023/5/31 17:32
  */
  @ApiLog("根据指定部门找到关联账号内容集合")
  @GetMapping("/getAccountValueListByDeptIds")
  public ApiResponse<ArrayList<String>> getResAccountIdListByDictDepartmentIds(@RequestParam List<String> departmentId) {
    return ApiResponse.success(dictDepartmentService.getResAccountValueListByDictDepartmentIds(departmentId));
  }

}

