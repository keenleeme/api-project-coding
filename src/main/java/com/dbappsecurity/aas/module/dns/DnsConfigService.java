package com.dbappsecurity.aas.module.dns;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.system.oshi.OshiUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.exception.ServiceException;
import com.google.common.net.InetAddresses;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

/**
 * DNS配置 - 服务
 *
 * @author spike.wang
 * @ClassName DnsConfigService.java
 * @createTime 2022/6/2 17:02:00
 */
@Slf4j
@Service
public class DnsConfigService {

  /**
   * DNS 配置文件路径
   */
  private static final String DNS_CONFIG_FILE = "/etc/resolv.conf";

  /**
   * DNS 配置模板文件路径
   */
  private final String dnsConfigTemplateFilePath;

  public DnsConfigService(AppConfig appConfig) {
    String confTemplateFilePath = appConfig.getConfTemplateFilePath();
    this.dnsConfigTemplateFilePath = new File(confTemplateFilePath, "resolv.conf").getAbsolutePath();
  }

  /**
   * 获取操作系统的DNS配置
   *
   * @return com.dbappsecurity.aas.module.device.dns.DnsConfig 操作系统的DNS配置
   *
   * @author spike.wang
   * @date 2022/6/2 21:03
   */
  public DnsConfig getDnsConfig() {
    //系统的DNS地址列表，让Oshi帮我们读取，如果自己写的话得考虑各种内容格式、注释跳过、内容截取等逻辑
    String[] dnsServers = OshiUtil.getOs().getNetworkParams().getDnsServers();

    DnsConfig dnsConfig = new DnsConfig();
    if (dnsServers.length > 0) {
      //第一条DNS地址即为首选DNS地址
      dnsConfig.setFirstDns(dnsServers[0]);
      if (dnsServers.length > 1) {
        //第二条DNS地址即为备选DNS地址
        dnsConfig.setSecondDns(dnsServers[1]);
        //不考虑第三条DNS地址（resolv.conf可以配置3条DNS服务器地址）
      }
    }

    return dnsConfig;
  }

  /**
   * 更新操作系统的DNS配置
   *
   * @param dnsConfig DNS配置信息
   *
   * @return com.dbappsecurity.aas.module.device.dns.DnsConfig 更新后的DNS配置信息
   *
   * @author spike.wang
   * @date 2022/6/2 21:07
   */
  public DnsConfig updateDnsConfig(DnsConfig dnsConfig) {

    //校验DNS配置信息的合法性
    this.validDnsConfig(dnsConfig);

    //配置模板文件
    Path templateFilePath = Path.of(this.dnsConfigTemplateFilePath);
    //DNS配置文件
    Path dnsConfigFilePath = Path.of(DNS_CONFIG_FILE);

    log.info("正在写入DNS配置文件{}", dnsConfigFilePath.toString());
    try {
      this.writeDnsConfFile(templateFilePath, dnsConfigFilePath, dnsConfig);
    } catch (IOException e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, e, "无法修改DNS配置");
    }
    log.info("DNS配置文件写入完成");

    return this.getDnsConfig();
  }

  /**
   * 验证DNS配置是否合法
   *
   * @param dnsConfig DNS配置信息
   *
   * @throws ServiceException DNS配置信息不合法
   * @author spike.wang
   * @date 2022/6/2 21:23
   */
  private void validDnsConfig(DnsConfig dnsConfig) {
    //IP格式非法时的错误消息：DNS地址xxxx和yyyy不是有效的IP地址
    StringJoiner invalidAddressMsg = new StringJoiner("和", "DNS地址", "不是有效的IP地址");

    //配置是否有效
    boolean valid = true;

    //校验首选DNS合法性，必须是有效的IP地址才允许配置
    String firstDns = dnsConfig.getFirstDns();
    if (CharSequenceUtil.isNotEmpty(firstDns) && (!InetAddresses.isInetAddress(firstDns))) {
      invalidAddressMsg.add(firstDns);
      valid = false;
    }

    //校验备选DNS合法性
    String secondDns = dnsConfig.getSecondDns();
    if (CharSequenceUtil.isNotEmpty(secondDns) && (!InetAddresses.isInetAddress(secondDns))) {
      invalidAddressMsg.add(secondDns);
      valid = false;
    }

    if (!valid) {
      throw ServiceExceptionUtil
          .buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, invalidAddressMsg.toString());
    }
  }

  /**
   * 把DNS配置信息写入配置文件
   *
   * @param templateFilePath  DNS配置模板文件
   * @param dnsConfigFilePath 生成的DNS配置文件
   * @param dnsConfig         新的DNS配置信息
   *
   * @author spike.wang
   * @date 2022/6/2 21:24
   */
  private void writeDnsConfFile(Path templateFilePath, Path dnsConfigFilePath, DnsConfig dnsConfig) throws IOException {
    //参数信息，用于在模板文件中替换变量
    StringJoiner nameServerLineJoiner = new StringJoiner("\nnameserver ", "nameserver ", "");
    nameServerLineJoiner.setEmptyValue("");

    String firstDns = dnsConfig.getFirstDns();
    if (CharSequenceUtil.isNotEmpty(firstDns)) {
      nameServerLineJoiner.add(firstDns);
    }

    String secondDns = dnsConfig.getSecondDns();
    if (CharSequenceUtil.isNotEmpty(secondDns)) {
      nameServerLineJoiner.add(secondDns);
    }

    Map<String, String> dnsConfigFileParamMap = Map.of(
        "now", DateUtil.now(),
        "confContent", nameServerLineJoiner.toString()
    );

    StringSubstitutor stringSubstitutor = new StringSubstitutor(dnsConfigFileParamMap);
    //不使用setEnableSubstitutionInVariables以防止意外的安全问题

    //读取DNS配置模板文件
    String configTemplate = Files.readString(templateFilePath, StandardCharsets.UTF_8);
    log.info("已读取DNS配置模板文件");

    //使用参数替换模板，生成DNS配置文件内容
    String configFileContent = stringSubstitutor.replace(configTemplate);
    log.info("已生成DNS配置文件内容：{}", configFileContent);

    //写入配置文件
    Files.writeString(dnsConfigFilePath, configFileContent, StandardCharsets.UTF_8, StandardOpenOption.WRITE,
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    log.info("已写入DNS配置文件");

    //把模板文件的权限复制到配置文件，此处权限不写死，现场如果要改配置文件的权限时，直接改模板文件的权限即可，无需改代码
    PosixFileAttributes fileAttributes = Files.readAttributes(templateFilePath, PosixFileAttributes.class);
    Set<PosixFilePermission> permissions = fileAttributes.permissions();
    log.info("正在复制DNS配置文件的权限：{}", PosixFilePermissions.toString(permissions));

    Files.setPosixFilePermissions(dnsConfigFilePath, permissions);
    log.info("已成功设置DNS配置文件的权限");
  }

}
