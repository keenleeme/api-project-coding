package com.dbappsecurity.aas.module.license.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.dbapp.licence.licsdkjava.bean.dto.ProductSnInfoDTO;
import com.dbapp.licence.licsdkjava.enums.ErrorCodeEnum;
import com.dbapp.licence.licsdkjava.enums.ProductSnSourceEnum;
import com.dbapp.licence.licsdkjava.exceptions.LicException;
import com.dbapp.licence.licsdkjava.helper.SignHandler;
import com.dbapp.licence.licsdkjava.helper.SignHelper;
import com.dbappsecurity.aas.common.file.FileDownloadDTO;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.license.entity.LicenseMachineCodeDTO;
import com.dbappsecurity.aas.module.license.entity.ProductSNDTO;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * License 相关服务
 *
 * @author spike.wang
 * @ClassName LicenseService.java
 * @createTime 2022/9/17 16:58:00
 */
@Slf4j
@Service
public class LicenseService {


  private final SignHandler signHandler;

  /**
   * 应用缓存目录
   */
  private final String appCacheDir;

  /**
   * License 工作空间
   */
  private final String licenseDir;


  public LicenseService(SignHandler signHandler, AppConfig appConfig) {
    this.signHandler = signHandler;
    this.appCacheDir = appConfig.getCachePath();
    this.licenseDir = appConfig.getLicense().getLocalCacheDir();
  }

  /**
   * 读取产品识别码
   *
   * @return com.dbappsecurity.aas.module.license.entity.ProductSNDTO 产品识别码读取结果
   *
   * @author spike.wang
   * @date 2022/9/17 17:41
   */
  public ProductSNDTO readProductSN() {
    ProductSnInfoDTO productSnInfoDTO = this.signHandler.readProductSn();
    String productSn = productSnInfoDTO.getProductSn();
    ProductSnSourceEnum from = productSnInfoDTO.getFrom();
    String snFromCode = from == null ? null : from.getCode();

    return new ProductSNDTO()
        .setProductSN(productSn)
        .setProductSNFrom(snFromCode);
  }

  /**
   * 导出许可备份文件
   *
   * @return com.dbappsecurity.aas.common.file.FileDownloadDTO 许可备份文件路径，前端下载完成后删除
   *
   * @author spike.wang
   * @date 2022/9/20 21:48
   */
  public FileDownloadDTO getLicenseBackup() {
    String fileName = LocalDateTimeUtil.format(LocalDateTime.now(), "'DASL_backup_'yyyyMMddHHmmss'.lic'");
    Path licenseExportPath = Path.of(this.appCacheDir, fileName);

    try (InputStream licenceFileStream = this.signHandler.getLicenceFileStream()) {
      Files.createDirectories(licenseExportPath.getParent());
      Files.copy(licenceFileStream, licenseExportPath);
    } catch (LicException e) {
      log.warn("License 生成备份文件失败", e);
      //SDK备份未通过，从异常信息中获取异常枚举，作为接口错误返回给前端
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) errorCodeEnum.getMessage());
      } else {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "许可备份文件生成失败");
      }
    } catch (Exception e) {
      log.warn("License 备份出现未知异常", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, (Object) "许可备份文件生成失败");
    }

    //许可备份文件在磁盘上的绝对路径
    String licenseExportFileAbsolutePath = licenseExportPath.toAbsolutePath().toString();

    return new FileDownloadDTO().setDownloadFilePath(licenseExportFileAbsolutePath);
  }

  /**
   * 获取机器码
   *
   * @return com.dbappsecurity.audit.module.license.entity.LicenseMachineCodeDTO 机器码数据实体
   *
   * @author spike.wang
   * @date 2024/11/21 20:44
   */
  public LicenseMachineCodeDTO getMachineCode() {
    String machineCode = SignHelper.readMachineCode(this.licenseDir);

    return new LicenseMachineCodeDTO().setMachineCode(machineCode);
  }


}
