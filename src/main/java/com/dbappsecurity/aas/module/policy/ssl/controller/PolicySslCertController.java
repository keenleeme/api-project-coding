package com.dbappsecurity.aas.module.policy.ssl.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertBO;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertDelDTO;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertQuery;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO;
import com.dbappsecurity.aas.module.policy.ssl.service.PolicySslCertService;
import com.dbappsecurity.aas.module.policy.ssl.service.SslCertConfHandler;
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
 * ssl证书策略配置表 前端控制器
 *
 * @author stream.shen
 * @createTime 2023/03/30 17:37:00
 */
@RestController
@RequestMapping("/api/policySslCert")
public class PolicySslCertController {

  /**
   * ssl证书策略配置表 服务
   */
  private final PolicySslCertService policySslCertService;

  public PolicySslCertController(PolicySslCertService policySslCertService) {
    this.policySslCertService = policySslCertService;
  }

  /**
   * 新增ssl证书策略配置表
   *
   * @param policySslCert 新增ssl证书策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @ApiLog("新增ssl证书策略配置表")
  @PostMapping
  @ReturningAdviceKafka(handler = {SslCertConfHandler.class})
  public ApiResponse<PolicySslCertBO> addPolicySslCert(
      @RequestBody @Validated(CreateGroup.class) PolicySslCertBO policySslCert) {
    return ApiResponse.success(policySslCertService.addPolicySslCert(policySslCert));
  }

  /**
   * 修改ssl证书策略配置表
   *
   * @param policySslCert 修改ssl证书策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @ApiLog("修改ssl证书策略配置表")
  @PutMapping
  @ReturningAdviceKafka(handler = {SslCertConfHandler.class})
  public ApiResponse<PolicySslCertBO> updatePolicySslCert(
      @RequestBody @Validated(UpdateGroup.class) PolicySslCertBO policySslCert) {
    return ApiResponse.success(policySslCertService.updatePolicySslCert(policySslCert));
  }

  /**
   * 查询ssl证书策略配置表列表
   *
   * @param policySslCert ssl证书策略配置表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO>>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @ApiLog("查询ssl证书策略配置表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<PolicySslCertVO>> getPolicySslCertPages(
      @RequestBody @Validated PolicySslCertQuery policySslCert) {
    return ApiResponse.success(policySslCertService.getPolicySslCertPages(policySslCert));
  }

  /**
   * 获取单个ssl证书策略配置表
   *
   * @param policySslCertId ssl证书策略配置表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @ApiLog("获取单个ssl证书策略配置表")
  @GetMapping("/{policySslCertId}")
  public ApiResponse<PolicySslCertVO> getPolicySslCert(@PathVariable Long policySslCertId) {
    return ApiResponse.success(policySslCertService.getPolicySslCert(policySslCertId));
  }

  /**
   * 删除ssl证书策略配置表
   *
   * @param dto ssl证书策略配置表ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO>>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @ApiLog("删除ssl证书策略配置表")
  @DeleteMapping
  @ReturningAdviceKafka(handler = {SslCertConfHandler.class})
  public ApiResponse<ArrayList<PolicySslCertVO>> delete(@RequestBody PolicySslCertDelDTO dto) {
    return ApiResponse.success(policySslCertService.delete(dto.getPolicySslCertId()));
  }

  /**
   * 批量修改ssl证书策略配置状态
   *
   * @param policySslCertBO ssl证书策略配置表实体对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2023/3/31 15:54
  */
  @ApiLog("批量修改ssl证书策略配置状态")
  @PutMapping("/batchEditStatus")
  @ReturningAdviceKafka(handler = {SslCertConfHandler.class})
  public ApiResponse<ArrayList<String>> batchEditStatus(@RequestBody @Validated(BatchEditGroup.class) PolicySslCertBO policySslCertBO){
    return ApiResponse.success(policySslCertService.batchEditStatus(policySslCertBO));
  }

}

