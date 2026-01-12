package com.dbappsecurity.aas.module.license.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbapp.licence.licsdkjava.enums.ErrorCodeEnum;
import com.dbapp.licence.licsdkjava.enums.OnlineActiveStatusEnum;
import com.dbapp.licence.licsdkjava.exceptions.LicException;
import com.dbapp.licence.licsdkjava.helper.SignHandler;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LicenseImportEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.license.entity.LicenseActiveParamDTO;
import com.dbappsecurity.aas.module.license.entity.LicenseFileActiveResultDTO;
import com.dbappsecurity.aas.module.license.entity.LicenseOnlineActiveResultDTO;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.io.File;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Service;

/**
 * License激活服务
 *
 * @author spike.wang
 * @ClassName LicenseActiveService.java
 * @createTime 2022/9/20 9:54:00
 */
@Slf4j
@Service
public class LicenseActiveService {

  /**
   * SDK中的许可处理入口
   */
  private final SignHandler signHandler;

  private final HengnaoService hengnaoService;

  public LicenseActiveService(SignHandler signHandler, HengnaoService hengnaoService) {
    this.signHandler = signHandler;
    this.hengnaoService = hengnaoService;
  }

  /**
   * 许可在线激活
   *
   * @param activeParamDTO 许可在线激活参数
   *
   * @return com.dbappsecurity.aas.module.license.entity.LicenseOnlineActiveResultDTO 许可在线激活结果
   *
   * @throws ServiceException 许可在线激活失败
   * @author spike.wang
   * @date 2022/9/20 20:32
   */
  public LicenseOnlineActiveResultDTO onlineActive(LicenseActiveParamDTO activeParamDTO) {
    //产品识别码，不为空，但此层业务不做判断，SDK中有更详细的判断，接口层也有一层一层的校验
    String productSN = activeParamDTO.getProductSN();
    productSN = CharSequenceUtil.trim(productSN);

    //许可接收邮箱，可为空，许可进入异步激活流程时才使用
    String receiverEmail = activeParamDTO.getLicenseReceiverEmail();
    receiverEmail = CharSequenceUtil.trim(receiverEmail);

    //许可激活结果状态码
    Integer statusCode = null;
    try {
      //在线激活
      OnlineActiveStatusEnum onlineActiveStatusEnum = this.signHandler.signOnlineWithProductIdentifyCodeAndEmail(
          productSN, receiverEmail);
      //在线激活结果中包含了结果状态，走到这一步，没有异常，说明已经进入了激活正常流程，各种校验均已通过，且远程服务器已经接受了激活请求
      if (onlineActiveStatusEnum != null) {
        //把在线激活状态码返回前端
        String statusCodeString = onlineActiveStatusEnum.getCode();
        statusCode = Integer.valueOf(statusCodeString);
      }
      EventPublisher.publishEventAsync(new LicenseImportEvent(null));
    } catch (LicException e) {
      log.warn("License 在线激活失败", e);
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        //SDK校验未通过，或远程服务器校验未通过，此时仿照Demo中的逻辑，以及SDK中的逻辑，读取一下异常枚举，把错误信息当做接口异常抛出去
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_ACTIVATION_UNFINISHED, e,
            errorCodeEnum.getMessage());
      }
    } catch (Exception e) {
      //其他异常
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, e, "License 激活出现未知异常");
    }

    if (statusCode == null) {
      //状态码为空，可能的原因：在线激活没能获取到结果，在线激活时校验未通过且没有获取到未通过原因
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "无法获取 License 激活结果");
    }

    return new LicenseOnlineActiveResultDTO().setLicenseOnlineActiveResult(statusCode);
  }


  /**
   * 通过文件激活许可
   *
   * @param fileUploadDTO 文件上传参数对象
   *
   * @return com.dbappsecurity.aas.module.license.entity.LicenseFileActiveResultDTO 许可激活结果
   *
   * @throws ServiceException 许可激活失败
   * @author spike.wang
   * @date 2022/9/20 19:33
   */
  public LicenseFileActiveResultDTO licenseFileActive(FileUploadDTO fileUploadDTO) {
    LicenseFileActiveResultDTO licenseFileActiveResult = new LicenseFileActiveResultDTO();
    //简单校验：文件是否存在，且是文件，不是目录
    String licenseActiveFilePath = fileUploadDTO.getUploadFilePath();
    if (!FileUtil.isFile(licenseActiveFilePath)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "许可文件不存在");
    }

    if (licenseActiveFilePath.contains("..") || !licenseActiveFilePath.endsWith(".lic")) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "许可文件名不合法");
    }

    try {
      //这一步不做更详细的解析，只要许可校验通过，就认为许可激活成功
      String decodeData = this.signHandler.licenceCheckAndParse(licenseActiveFilePath);
      log.info("License校验成功，内容：{}", decodeData);
      EventPublisher.publishEventAsync(new LicenseImportEvent(decodeData));
    } catch (LicException e) {
      //许可激活失败，按照Demo中的动作和SDK中的动作，把错误原因作为异常抛出
      log.warn("License文件{}激活失败", licenseActiveFilePath, e);
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) errorCodeEnum.getMessage());
      } else {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "未知错误");
      }
    } catch (Exception e) {
      //许可激活期间出现其他异常，认为意外
      log.warn("License文件{}激活时出现未知错误", licenseActiveFilePath, e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "未知错误");
    } finally {
      //不管许可激活成功还是失败，都删除掉原始文件
      FileUtils.deleteQuietly(new File(licenseActiveFilePath));
    }

    // 许可导入成功后，如果恒脑开关已开，则触发恒脑配置中的许可验证，验证不通过则也允许正常导入，但是把对应的恒脑关闭提示返回给前端。
    HengnaoDbConfig hengnaoDbConfig = hengnaoService.getHengnaoDbConfig();
    if (EnableStatusEnum.ENABLE.getValue().equals(hengnaoDbConfig.getHengnaoEnable())) {
      // 如果新许可中的智能体授权数量小于等于0，则警告：许可中无AI对接许可，已自动关闭对接功能。
      long licenseDasAiCount = this.hengnaoService.getLicenseDasAiCount();
      log.info("恒脑开关已开，触发恒脑配置中的许可验证，智能体授权数量：{}", licenseDasAiCount);
      if (licenseDasAiCount <= 0) {
        licenseFileActiveResult.setLicenseImportWarningInfo("许可中无AI对接许可，已自动关闭对接功能。");
      } else if (licenseDasAiCount <= this.hengnaoService.getDistributeNodeCount()){
        // 如果新许可中的智能体授权数量大于0，但小于分布式中的设备总数，则提示：许可中的AI授权限制数量小于分布式中的设备总数，已自动关闭对接功能。
        licenseFileActiveResult.setLicenseImportWarningInfo("许可中的AI授权限制数量小于分布式中的设备总数，已自动关闭对接功能。");
      }
      // 判断是否需要关闭恒脑开关
      if (CharSequenceUtil.isNotBlank(licenseFileActiveResult.getLicenseImportWarningInfo())) {
        hengnaoDbConfig.setHengnaoEnable(EnableStatusEnum.DISABLE.getValue());
        this.hengnaoService.updateHengnaoDbConfig(hengnaoDbConfig, false);
      }
    }

    return licenseFileActiveResult
        .setLicenseFileActiveSuccess(true);
  }


}
