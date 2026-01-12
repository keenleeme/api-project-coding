package com.dbappsecurity.aas.module.dict.person.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.dict.person.aop.RefreshBehaviorPolicy;
import com.dbappsecurity.aas.module.dict.person.entity.DictPerson.OperationGroup;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonBO;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonDelDTO;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonQuery;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO;
import com.dbappsecurity.aas.module.dict.person.service.DictPersonService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import java.util.ArrayList;
import java.util.Set;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 人员信息字典 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:40:00
 */
@RestController
public class DictPersonController {

  private static final String URL = "/api/dict/person";
  /**
   * 人员信息字典 服务
   */
  private final DictPersonService dictPersonService;

  public DictPersonController(DictPersonService dictPersonService) {
    this.dictPersonService = dictPersonService;
  }

  /**
   * 新增人员信息字典
   *
   * @param dictPerson 新增人员信息字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.person.entity.DictPerson>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("新增人员信息字典")
  @RefreshBehaviorPolicy
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  @PostMapping(URL)
  public ApiResponse<DictPersonBO> addDictPerson(@RequestBody @Validated(CreateGroup.class) DictPersonBO dictPerson) {
    dictPerson.setPersonSource(SourceEnum.USER.getValue());
    return ApiResponse.success(dictPersonService.addDictPerson(dictPerson));
  }

  /**
   * 修改人员信息字典
   *
   * @param dictPerson 修改人员信息字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.person.entity.DictPerson>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("修改人员信息字典")
  @RefreshBehaviorPolicy
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  @PutMapping(URL)
  public ApiResponse<DictPersonBO> updateDictPerson(
      @RequestBody @Validated(UpdateGroup.class) DictPersonBO dictPerson) {
    dictPerson.setPersonSource(SourceEnum.USER.getValue());
    return ApiResponse.success(dictPersonService.updateDictPerson(dictPerson));
  }

  /**
   * 查询人员信息字典列表
   *
   * @param dictPerson 人员信息字典查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages
      * < com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("查询人员信息字典列表")
  @PostMapping(URL + "/query")
  public ApiResponse<Pages<DictPersonVO>> getDictPersonPages(@RequestBody @Validated DictPersonQuery dictPerson) {
    return ApiResponse.success(dictPersonService.getDictPersonPages(dictPerson));
  }

  /**
   * 获取单个人员信息字典
   *
   * @param personId 人员信息字典ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("获取单个人员信息字典")
  @GetMapping(URL + "/{personId}")
  public ApiResponse<DictPersonVO> getDictPerson(@PathVariable Long personId) {
    return ApiResponse.success(dictPersonService.getDictPerson(personId));
  }

  /**
   * 删除人员信息字典
   *
   * @param dto 人员信息字典ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList
      * < com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("删除人员信息字典")
  @RefreshBehaviorPolicy
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  @DeleteMapping(URL)
  public ApiResponse<ArrayList<DictPersonVO>> delete(@RequestBody DictPersonDelDTO dto) {
    return ApiResponse.success(dictPersonService.delete(dto.getPersonId()));
  }

  /**
   * 批量 删除 人员与部门组织的关联关系
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/12 16:49
   */
  @ApiLog("批量 删除 人员与部门组织的关联关系")
  @RefreshBehaviorPolicy
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  @DeleteMapping(value = "/api/personDepartment")
  public ApiResponse<DictPersonVO> deleteBatchRelation(@RequestBody @Validated(OperationGroup.class) DictPersonBO dictPerson) {
    return ApiResponse.success(dictPersonService.deleteBatchRelation(dictPerson));
  }

  /**
   * 批量 增加 人员与部门组织的关联关系
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/12 16:49
   */
  @ApiLog("批量 增加 人员与部门组织的关联关系")
  @RefreshBehaviorPolicy
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  @PostMapping(value = "/api/personDepartment")
  public ApiResponse<DictPersonVO> addBatchRelation(
      @RequestBody @Validated(OperationGroup.class) DictPersonBO dictPerson) {
    return ApiResponse.success(dictPersonService.addBatchRelation(dictPerson));
  }

  /**
   * 查询全部人员信息（不分页）
   *
   * @param departmentId           部门组织主键ID，查询此部门组织下的人员，多个部门组织用逗号隔开
   * @param includeChildDepartment 是否包含子部门的数据，true：把所有子部门的人员列表也一起查询出来，false：不查询子部门的人员列表，仅查询直接挂载到此部门的人员列表。默认false
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.dict.person.entity.DictPersonBO>>
   *
   * @author stream.shen
   * @date 2022/5/16 17:08
   */
  @ApiLog("查询全部人员信息（不分页）")
  @GetMapping(URL + "/all")
  public ApiResponse<ArrayList<DictPersonBO>> getAllPerson(@RequestParam Set<Long> departmentId,
      @RequestParam(defaultValue = "false") Boolean includeChildDepartment) {
    return ApiResponse.success(dictPersonService.getAllPerson(departmentId, includeChildDepartment));
  }
}

