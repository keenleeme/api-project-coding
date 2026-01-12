package com.dbappsecurity.aas.module.license.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbapp.licence.licsdkjava.enums.ErrorCodeEnum;
import com.dbapp.licence.licsdkjava.exceptions.LicException;
import com.dbapp.licence.licsdkjava.helper.SignHandler;
import com.dbappsecurity.aas.common.file.FileDownloadDTO;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.license.entity.LicenseActiveParamDTO;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * License许可申请文件相关服务
 *
 * @author spike.wang
 * @ClassName LicenseSignFileService.java
 * @createTime 2022/9/20 15:06:00
 */
@Slf4j
@Service
public class LicenseSignFileService {


  private final SignHandler signHandler;

  /**
   * 应用缓存目录
   */
  private final String appCacheDir;


  public LicenseSignFileService(SignHandler signHandler, AppConfig appConfig) {
    this.signHandler = signHandler;
    this.appCacheDir = appConfig.getCachePath();
  }




  /**
   * 离线激活，生成离线激活文件
   *
   * @param activeParamDTO 离线激活参数
   *
   * @return com.dbappsecurity.aas.common.file.FileDownloadDTO 离线激活申请文件，供前端下载，前端下载之后删除
   *
   * @author spike.wang
   * @date 2022/9/20 20:43
   */
  public FileDownloadDTO makeOfflineSignFile(LicenseActiveParamDTO activeParamDTO) {
    //产品识别码，不能为空。此处不做空值校验，SDK中有更详细的校验，接口层也有一层一层的校验
    String productSN = activeParamDTO.getProductSN();
    productSN = CharSequenceUtil.trim(productSN);

    //许可接收邮箱，不能为空，此处不做空值校验，SDK中有更详细的校验
    String receiverEmail = activeParamDTO.getLicenseReceiverEmail();
    receiverEmail = CharSequenceUtil.trim(receiverEmail);

    //离线激活申请文件，固定前缀和扩展名，将会在SDK生成数据后写入磁盘
    String fileName = LocalDateTimeUtil.format(LocalDateTime.now(), "'DASL_offline_'yyyyMMddHHmmss'.reqx'");
    Path signFilePath = Path.of(this.appCacheDir, fileName);

    //调用SDK，获取离线激活申请文件内容流，写入磁盘
    try (InputStream inputStream = this.signHandler.genSignOfflineFileWithProductIdentifyCodeStream(productSN,
        receiverEmail)) {
      //一级一级创建父级目录，防止文件所在的目录不存在
      Files.createDirectories(signFilePath.getParent());
      //把SDK返回的离线激活申请文件内容流写入磁盘，替换已存在的文件
      Files.copy(inputStream, signFilePath, StandardCopyOption.REPLACE_EXISTING);
    } catch (LicException e) {
      log.warn("License 生成离线激活申请文件失败", e);
      //SDK校验未通过，从异常信息中获取异常枚举，作为接口错误返回给前端
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) errorCodeEnum.getMessage());
      } else {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "离线激活申请文件生成失败");
      }
    } catch (Exception e) {
      log.warn("License 离线激活文件处理出现未知错误", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "离线激活申请文件生成失败");
    }

    //获取离线激活申请文件的绝对路径
    String signFileAbsolutePath = signFilePath.toAbsolutePath().toString();

    return new FileDownloadDTO().setDownloadFilePath(signFileAbsolutePath);
  }

  /**
   * 人工激活，生成人工激活申请文件
   *
   * @param licenseReceiverEmail 许可接收邮箱
   *
   * @return com.dbappsecurity.aas.common.file.FileDownloadDTO 人工激活申请文件，供前端下载，前端下载之后删除
   *
   * @author spike.wang
   * @date 2022/9/20 20:49
   */
  public FileDownloadDTO makeManualSignFile(String licenseReceiverEmail) {
    licenseReceiverEmail = CharSequenceUtil.trim(licenseReceiverEmail);

    //人工激活申请文件，固定名称，将会在SDK生成数据后写入磁盘
    String fileName = LocalDateTimeUtil.format(LocalDateTime.now(), "'DASL_manual_'yyyyMMddHHmmss'.reqx'");
    Path signFilePath = Path.of(this.appCacheDir, fileName);

    //调用SDK，生成人工激活申请文件内容的输入流，写入磁盘
    try (InputStream inputStream = this.signHandler.genManualSignFileStream(licenseReceiverEmail)) {
      //一级一级创建父级目录，防止文件所在的目录不存在
      Files.createDirectories(signFilePath.getParent());
      //把SDK返回的人工激活申请文件内容流写入磁盘，替换已存在的文件
      Files.copy(inputStream, signFilePath, StandardCopyOption.REPLACE_EXISTING);
    } catch (LicException e) {
      log.warn("License 生成离线激活申请文件失败", e);
      //SDK校验未通过，从异常信息中获取异常枚举，作为接口错误返回给前端
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) errorCodeEnum.getMessage());
      } else {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "人工激活申请文件生成失败");
      }
    } catch (Exception e) {
      log.warn("License 人工激活处理出现未知错误", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "人工激活申请文件生成失败");
    }

    //获取人工激活申请文件的绝对路径
    String signFileAbsolutePath = signFilePath.toAbsolutePath().toString();

    return new FileDownloadDTO().setDownloadFilePath(signFileAbsolutePath);
  }
}
