package com.dbappsecurity.aas.module.system.ipgeo.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.system.ipgeo.entity.IPGeolocationVO;
import com.dbappsecurity.aas.utils.CmdUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * IP地理库服务类
 *
 * @author zhen.li
 * @ClassName IPGeolocationService.java
 * @createTime 2025/9/23 14:48:00
 */
@Slf4j
@Service
public class IPGeolocationService {

  private final DictIpService dictIpService;

  public IPGeolocationService(DictIpService dictIpService) {
    this.dictIpService = dictIpService;
  }

  /**
   * 根据IP地址查询地理位置信息
   *
   * @param ipAddress IP地址
   *
   * @return IPGeolocationVO IP地理位置信息
   *
   * @author zhen.li
   * @createTime 2025/9/23 14:48
   */
  public IPGeolocationVO getIPGeolocation(String ipAddress) {
    IPGeolocationVO result = new IPGeolocationVO();
    result.setIpAddress(ipAddress);
    try {
      // 1. 根据IP地址在安全域配置中匹配
      List<DictIp> dictIpList = dictIpService.getDomainByDictIpReturnList(ipAddress);
      if (!dictIpList.isEmpty()) {
        StringBuilder securityZoneBuilder = new StringBuilder();
        for (DictIp dictIp : dictIpList) {
          if (!securityZoneBuilder.isEmpty()) {
            securityZoneBuilder.append(",");
          }
          String domainName = dictIp.getIpDictName();
          String regionName = dictIp.getIpDictRegionName();
          if (StrUtil.isNotBlank(regionName)) {
            securityZoneBuilder.append(domainName).append("(").append(regionName).append(")");
          } else {
            securityZoneBuilder.append(domainName);
          }
        }
        result.setSecurityZone(securityZoneBuilder.toString());
        log.info("IP地址 {} 匹配到安全域：{}", ipAddress, result.getSecurityZone());
      }

      // 2. 调用脚本获取地理位置信息
      String[] cmd = {"/aas/backend/tools/ipRegionTransTool", ipAddress};
      String scriptResult = CmdUtil.execute(cmd);
      if (StrUtil.isNotBlank(scriptResult)) {
        parseScriptResult(scriptResult, result);
        log.info("IP地址 {} 地理位置查询成功：国家={}, 省份={}, 城市={}",
            ipAddress, result.getCountry(), result.getProvince(), result.getCity());
      } else {
        log.warn("IP地址 {} 地理位置脚本返回结果为空", ipAddress);
      }
    } catch (Exception e) {
      log.error("查询IP地理位置信息失败，IP地址：{}", ipAddress, e);
      // 即使出现异常，也返回已获取的部分信息
    }

    return result;
  }

  /**
   * 解析脚本返回结果 脚本返回格式为： "Country: 中国Province: 北京City: 北京"
   *
   * @param scriptResult 脚本返回结果
   * @param result       IP地理位置信息对象
   *
   * @author zhen.li
   * @createTime 2025/9/23 14:48
   */
  private void parseScriptResult(String scriptResult, IPGeolocationVO result) {
    try {
      if (StrUtil.isBlank(scriptResult)) {
        return;
      }
      String trimmedResult = scriptResult.trim();
      // 使用正则表达式匹配Country字段
      java.util.regex.Pattern countryPattern = java.util.regex.Pattern.compile("Country:\\s*([^P]*?)(?=Province:|$)");
      java.util.regex.Matcher countryMatcher = countryPattern.matcher(trimmedResult);
      if (countryMatcher.find()) {
        String country = countryMatcher.group(1).trim();
        if (StrUtil.isNotBlank(country) && !"局域网".equals(country)) {
          result.setCountry(country);
        }
      }
      // 使用正则表达式匹配Province字段
      java.util.regex.Pattern provincePattern = java.util.regex.Pattern.compile("Province:\\s*([^C]*?)(?=City:|$)");
      java.util.regex.Matcher provinceMatcher = provincePattern.matcher(trimmedResult);
      if (provinceMatcher.find()) {
        String province = provinceMatcher.group(1).trim();
        if (StrUtil.isNotBlank(province) && !"局域网".equals(province)) {
          result.setProvince(province);
        }
      }
      // 使用正则表达式匹配City字段
      java.util.regex.Pattern cityPattern = java.util.regex.Pattern.compile("City:\\s*(.*)$");
      java.util.regex.Matcher cityMatcher = cityPattern.matcher(trimmedResult);
      if (cityMatcher.find()) {
        String city = cityMatcher.group(1).trim();
        if (StrUtil.isNotBlank(city) && !"局域网".equals(city)) {
          result.setCity(city);
        }
      }
    } catch (Exception e) {
      log.error("解析脚本返回结果失败：{}", scriptResult, e);
    }
  }

  /**
   * 导入IP地理库升级包
   *
   * @param uploadDTO 文件上传DTO
   *
   * @return 导入结果
   *
   * @author zhen.li
   * @createTime 2025/9/23 14:48
   */
  public String importIPGeolocationUpgradePkg(FileUploadDTO uploadDTO) {
    String uploadFilePath = uploadDTO.getUploadFilePath();
    File pkgFile = new File(uploadFilePath);

    try {
      // 1. 校验文件格式必须为pkg格式
      validatePkgFormat(pkgFile);

      // 2. 解压pkg文件
      decryptPkgFile(pkgFile);

      // 3. 读取解压后的zip文件内容并校验
      validateAndReplaceAwdbFiles(pkgFile);

      log.info("IP地理库升级包导入成功：{}", uploadFilePath);
      return "更新成功";

    } catch (Exception e) {
      log.error("IP地理库升级包导入失败：{}", uploadFilePath, e);
      // 清理临时文件
      if (pkgFile.exists()) {
        FileUtil.del(pkgFile);
      }
      throw e;
    }
  }

  /**
   * 校验pkg文件格式
   *
   * @param pkgFile pkg文件
   */
  private void validatePkgFormat(File pkgFile) {
    String fileAbsolutePath = pkgFile.getAbsolutePath();
    if (!fileAbsolutePath.endsWith(".pkg")) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "文件校验失败，请检查文件格式");
    }
    log.info("pkg文件格式校验通过：{}", fileAbsolutePath);
  }

  /**
   * 解压pkg文件
   *
   * @param pkgFile pkg文件
   */
  private void decryptPkgFile(File pkgFile) {
    String fileAbsolutePath = pkgFile.getAbsolutePath();
    log.info("开始解密pkg文件：{}", fileAbsolutePath);

    Process process = RuntimeUtil.exec("sh", "/aas/srv/sh_script/decrypt_policy_pkg.sh", fileAbsolutePath);

    // 获取进程输出
    String processResult = RuntimeUtil.getResult(process, StandardCharsets.UTF_8);

    // 等待进程结束并获取退出码
    int processExitValue;
    try {
      processExitValue = process.waitFor();
    } catch (Exception e) {
      log.warn("pkg文件解密进程等待结束时被中断", e);
      Thread.currentThread().interrupt();
      FileUtil.del(pkgFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "文件校验失败，请检查文件格式");
    }

    if (processExitValue != 0) {
      log.warn("pkg文件解密失败，进程输出：{}", processResult);
      FileUtil.del(pkgFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "文件校验失败，请检查文件格式");
    }

    log.info("pkg文件解密完成：{}", fileAbsolutePath);
  }

  /**
   * 校验并替换awdb文件
   *
   * @param pkgFile 解压后的文件
   */
  private void validateAndReplaceAwdbFiles(File pkgFile) {
    ZipFile zipFile = null;
    try {
      zipFile = new ZipFile(pkgFile, StandardCharsets.UTF_8);
      String targetFile1 = "IP_city_single_BD09_WGS84_ipv6.awdb";
      String targetFile2 = "IP_ultimate_all_multi_BD09_WGS84_awdb.awdb";
      String foundFile = null;
      ZipEntry foundEntry = null;

      // 遍历zip文件中的所有条目
      for (Enumeration<? extends ZipEntry> enumeration = zipFile.entries(); enumeration.hasMoreElements(); ) {
        ZipEntry entry = enumeration.nextElement();
        if (entry.isDirectory()) {
          continue;
        }

        String entryName = entry.getName();
        String fileName = entryName.substring(entryName.lastIndexOf("/") + 1);
        if (targetFile1.equals(fileName) || targetFile2.equals(fileName)) {
          foundFile = fileName;
          foundEntry = entry;
          break;
        }
      }

      if (foundFile == null || foundEntry == null) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "压缩包内文件名称校验失败，请检查文件名称");
      }
      // 替换目标文件
      replaceTargetFile(zipFile, foundEntry, foundFile);
      log.info("awdb文件校验和替换成功：{}", foundFile);
    } catch (IOException e) {
      log.error("读取zip文件失败", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "压缩包内文件名称校验失败，请检查文件名称");
    } finally {
      if (zipFile != null) {
        try {
          zipFile.close();
        } catch (IOException e) {
          log.error("关闭zip文件失败", e);
        }
      }
    }
  }

  /**
   * 替换目标文件
   *
   * @param zipFile  zip文件
   * @param entry    zip条目
   * @param fileName 文件名
   */
  private void replaceTargetFile(ZipFile zipFile, ZipEntry entry, String fileName) {
    String targetDir = "/aas/config/builtin/";
    String targetFilePath = targetDir + fileName;

    try (InputStream inputStream = zipFile.getInputStream(entry)) {
      File targetFile = new File(targetFilePath);

      // 确保目标目录存在
      File parentDir = targetFile.getParentFile();
      if (!parentDir.exists()) {
        parentDir.mkdirs();
      }

      // 复制文件到目标位置
      Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
      log.info("成功替换文件：{}", targetFilePath);
    } catch (IOException e) {
      log.error("替换文件失败：{}", targetFilePath, e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "压缩包内文件名称校验失败，请检查文件名称");
    }
  }
}
