package com.dbappsecurity.aas.module.dict.ip.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpDelDTO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpQuery;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpStatusBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpTestBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.system.filterRule.handler.FilterRuleHandler;
import java.util.ArrayList;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * IP字典 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/10 14:46:00
 */
@RestController
@RequestMapping("/api/dict/ip")
public class DictIpController {

  /**
   * IP字典 服务
   */
  private final DictIpService dictIpService;

  public DictIpController(DictIpService dictIpService) {
    this.dictIpService = dictIpService;
  }

  /**
   * 新增IP字典
   *
   * @param dictIp 新增IP字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.ip.entity.DictIp>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("新增IP字典")
  @PostMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, FilterRuleHandler.class})
  public ApiResponse<DictIpBO> addDictIp(@RequestBody @Validated(CreateGroup.class) DictIpBO dictIp) {
    dictIp.setIpDictSource(SourceEnum.USER);
    return ApiResponse.success(dictIpService.addDictIp(dictIp));
  }

  /**
   * 修改IP字典
   *
   * @param dictIp 修改IP字典实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.ip.entity.DictIp>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("修改IP字典")
  @PutMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, FilterRuleHandler.class})
  public ApiResponse<DictIpBO> updateDictIp(@RequestBody @Validated(UpdateGroup.class) DictIpBO dictIp) {
    dictIp.setIpDictSource(null);
    return ApiResponse.success(dictIpService.updateDictIp(dictIp));
  }

  /**
   * 查询IP字典列表
   *
   * @param dictIp IP字典查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages <
      * com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("查询IP字典列表")
  @PostMapping("/query")
  public ApiResponse<Pages<DictIpVO>> getDictIpPages(@RequestBody @Validated DictIpQuery dictIp) {
    return ApiResponse.success(dictIpService.getDictIpPages(dictIp));
  }

  /**
   * 获取单个IP字典
   *
   * @param ipDictId IP字典ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("获取单个IP字典")
  @GetMapping("/{ipDictId}")
  public ApiResponse<DictIpVO> getDictIp(@PathVariable Long ipDictId) {
    return ApiResponse.success(dictIpService.getDictIp(ipDictId));
  }

  /**
   * 删除IP字典
   *
   * @param dto IP字典ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("删除IP字典")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, FilterRuleHandler.class})
  public ApiResponse<ArrayList<DictIpVO>> delete(@RequestBody DictIpDelDTO dto) {
    return ApiResponse.success(dictIpService.delete(dto.getIpDictId()));
  }

  /**
   * 测试IP字典是否包含
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.dict.ip.entity.DictIpTestBO>
   *
   * @author stream.shen
   * @date 2022/5/10 15:21
   */
  @ApiLog("测试IP字典是否包含")
  @PostMapping("/test")
  public ApiResponse<DictIpTestBO> dictIpTest(@RequestBody @Validated DictIpTestBO dictIpTestBo) {
    return ApiResponse.success(dictIpService.dictIpTest(dictIpTestBo));
  }

  /**
   * 修改IP字典启停用状态
   *
   * @param dictIpStatusBO IP字典状态 业务对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DictIpVO>>
   * @author zhen.li
   * @date 2022/12/16 17:21
  */
  @ApiLog("修改IP字典启停用状态")
  @ReturningAdviceKafka(handler = {PolicyConfHandler.class, FilterRuleHandler.class})
  @PutMapping("/status")
  public ApiResponse<ArrayList<DictIpVO>> updateDictIpStatus(@RequestBody @Validated DictIpStatusBO dictIpStatusBO) {
    return ApiResponse.success(dictIpService.updateDictIpStatus(dictIpStatusBO));
  }

}

