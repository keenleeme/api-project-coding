package com.dbappsecurity.aas.module.policy.ssl.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertBO;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertQuery;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO;
import com.dbappsecurity.aas.module.policy.ssl.mapper.PolicySslCertMapper;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * ssl证书策略配置表 服务类
 *
 * @author stream.shen
 * @createTime 2023/03/30 17:37:00
 */
@Slf4j
@Service
public class PolicySslCertService extends ServiceImpl<PolicySslCertMapper, PolicySslCert> {

  private final SystemConfigService systemConfigService;

  public PolicySslCertService(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /**
   * 新增ssl证书策略配置表
   *
   * @param policySslCert 新增ssl证书策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  public PolicySslCertBO addPolicySslCert(PolicySslCertBO policySslCert) {
    //设置ssl证书私钥文件md5值
    File file = new File(policySslCert.getPolicySslCertFilePath());
    if (!file.exists()) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.FILE_NOT_EXISTS,"1");
    }
    String fileName = file.getName();
    String newFileDir = "/data/ssl/";
    if(CharSequenceUtil.isNotBlank(policySslCert.getPolicySslCertPassword())){
      policySslCert.setPolicySslCertPassword(systemConfigService.encryptValue(policySslCert.getPolicySslCertPassword()));
    }
    policySslCert.setPolicySslCertFileMd5(MD5.create().digestHex(file));
    policySslCert.setPolicySslCertFilePath(fileName);
    try {
      this.baseMapper.insert(policySslCert);
      //移动ssl证书文件到/data/ssl/目录下
      log.info("移动ssl证书文件，将临时文件{}保存为{}",policySslCert.getPolicySslCertFilePath(),newFileDir+fileName);
      File newFile = new File(newFileDir+policySslCert.getPolicySslCertId()+StringPool.UNDERSCORE+fileName);
      FileUtil.move(file,newFile,true);
    }catch (Exception e){
      log.error("创建SSL流量解密策略失败：{}",e.getMessage(),e);
      //删除移动的ssl证书文件
      FileUtil.del(newFileDir+policySslCert.getPolicySslCertId()+StringPool.UNDERSCORE+fileName);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SSL_ERROR,"1");
    }

    return policySslCert;
  }

  /**
   * 修改ssl证书策略配置表
   *
   * @param policySslCert 修改ssl证书策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  @Transactional(rollbackFor = Exception.class)
  public PolicySslCertBO updatePolicySslCert(PolicySslCertBO policySslCert) {
    if(CharSequenceUtil.isNotBlank(policySslCert.getPolicySslCertPassword())){
      policySslCert.setPolicySslCertPassword(systemConfigService.encryptValue(policySslCert.getPolicySslCertPassword()));
    }
    this.updateById(policySslCert);
    return policySslCert;
  }

  /**
   * 查询ssl证书策略配置表列表
   *
   * @param policySslCert ssl证书策略配置表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  public Pages<PolicySslCertVO> getPolicySslCertPages(PolicySslCertQuery policySslCert) {
    Page<PolicySslCertVO> page = this.baseMapper.findPolicySslCertPage(policySslCert.getPages().toMpPage(),
        policySslCert);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个ssl证书策略配置表
   *
   * @param policySslCertId ssl证书策略配置表ID
   *
   * @return com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  public PolicySslCertVO getPolicySslCert(Long policySslCertId) {
    PolicySslCertVO policySslCertVO = new PolicySslCertVO();
    PolicySslCert policySslCert = this.getById(policySslCertId);
    if (ObjectUtil.isNotNull(policySslCert)) {
      BeanUtils.copyProperties(policySslCert, policySslCertVO);
      policySslCert.setPolicySslCertPassword(null);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return policySslCertVO;
  }

  /**
   * 删除ssl证书策略配置表
   *
   * @param policySslCertId ssl证书策略配置表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO>
   *
   * @author stream.shen
   * @date 2023/03/30 17:37:00
   */
  public ArrayList<PolicySslCertVO> delete(Collection<Long> policySslCertId) {
    if (CollectionUtil.isEmpty(policySslCertId)) {
      return new ArrayList<>(0);
    }
    Wrapper<PolicySslCert> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        PolicySslCert::getPolicySslCertId, policySslCertId).getWrapper();
    List<PolicySslCert> policySslCertList = this.baseMapper.selectList(wrapper);
    ArrayList<PolicySslCertVO> voList = policySslCertList.stream().map(o -> {
      PolicySslCertVO vo = new PolicySslCertVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    //删除ssl密钥文件
    for (PolicySslCert sslCert : policySslCertList) {
      FileUtil.del("/data/ssl/"+sslCert.getPolicySslCertId()+StringPool.UNDERSCORE+sslCert.getPolicySslCertFilePath());
    }
    return voList;
  }

  /**
   * 批量修改ssl证书策略配置状态
   *
   * @param policySslCertBO ssl证书策略配置表实体对象
   * @return java.util.ArrayList<java.lang.String>
   * @author stream.shen
   * @date 2023/3/31 16:26
  */
  public ArrayList<String> batchEditStatus(PolicySslCertBO policySslCertBO) {
    List<String> policySslCertIdList = CharSequenceUtil.split(policySslCertBO.getPolicySslCertId(), StringPool.COMMA, 0, true, true);
    if (CollectionUtil.isEmpty(policySslCertIdList)) {
      return new ArrayList();
    }
    new LambdaUpdateChainWrapper<>(this.baseMapper)
        .in(PolicySslCert::getPolicySslCertId,policySslCertIdList)
        .update(new PolicySslCert().setPolicySslCertStatus(policySslCertBO.getPolicySslCertStatus()));
    return CollectionUtil.newArrayList(policySslCertIdList);
  }

}
