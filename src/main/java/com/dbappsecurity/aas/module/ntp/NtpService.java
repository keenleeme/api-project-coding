package com.dbappsecurity.aas.module.ntp;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

/**
 * NTP时间自动同步服务
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName NtpService.java
 * @createTime 2020/4/2 10:40:00
 */
@Slf4j
@Service
public class NtpService {

  /**
   * Chrony配置文件路径
   */
  @SuppressWarnings("squid:S1075")//chronyd配置文件只考虑Linux环境
  private static final String CHRONY_CONF_PATH = "/etc/chrony.conf";


  /**
   * Chrony服务停止指令（顺便停止一下NTP服务，防止机器上已有的NTP服务干扰）
   */
  private static final String[] CMD_STOP_CHRONY = new String[]{"sh", "-c",
          "systemctl stop chronyd; systemctl stop ntpd"};

  /**
   * Chrony服务启动指令
   */
  private static final String[] CMD_START_CHRONY = new String[]{"sh", "-c",
          "systemctl restart chronyd; systemctl enable chronyd"};

  /**
   * 默认的上游NTP服务器地址
   */
  private static final String DEFAULT_NTP_SERVER = "127.0.0.1";


  private final SystemConfigService systemConfigService;


  private final String ntpConfigTemplatePath;


  public NtpService(AppConfig appConfig,
      SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;

    String confTemplateFilePath = appConfig.getConfTemplateFilePath();
    this.ntpConfigTemplatePath = new File(confTemplateFilePath, "chrony.conf").getAbsolutePath();
  }


  /**
   * 获取时间同步配置
   *
   * @return com.dbappsecurity.aas.module.device.ntp.NtpConfig 时间同步配置
   * @author spike.wang
   * @date 2022/6/7 17:09
   */
  public NtpConfig getConfig() {
    return this.systemConfigService.getConfigBean(NtpConfig.class);
  }

  /**
   * 修改时间同步配置
   *
   * @param ntpConfig 时间同步配置对象
   * @return com.dbappsecurity.aas.module.device.ntp.NtpConfig 更新后的时间同步配置对象
   * @author spike.wang
   * @date 2022/6/8 10:59
   */
  public NtpConfig updateConfig(NtpConfig ntpConfig) {
    String ntpServer = ntpConfig.getNtpServer();
    Boolean ntpAutoSync = ntpConfig.getNtpAutoSync();

    //Chrony配置文件中的上游地址不能为空，所以当未打开同步开关时，就和127.0.0.1同步，相当于不与外界同步
    //注意当未打开同步开关时，也不能直接把chronyd服务关闭，因为将来上分布式之后，节点要强制和中心机做时间同步，
    //即使中心机不与外界同步，节点也要和中心机同步，所以中心机和节点的chronyd服务都得一直开着
    if (ntpAutoSync == null || !ntpAutoSync) {
      ntpServer = DEFAULT_NTP_SERVER;
    } else {
      //NTP上游服务器如果是空就取默认的IP（本机）
      ntpServer = CharSequenceUtil.trim(ntpServer);
      ntpServer = CharSequenceUtil.emptyToDefault(ntpServer, DEFAULT_NTP_SERVER);
    }

    //配置文件是否做了写入操作，有写入操作才做重启
    boolean configFileWrote;
    try {
      configFileWrote = this.writeConfigFile(ntpServer);
    } catch (IOException e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, e, "时间同步配置文件写入失败");
    }

    //配置文件写成功了才把配置入库，写库时可以确保配置文件已经写入了，至少功能已经可用，不至于出现“看起来配置更新成功但实际未生效”的现象
    this.systemConfigService.updateByConfigBean(ntpConfig);

    if (configFileWrote) {
      //配置文件做了变更，开始重启chronyd服务，使最新配置生效
      this.restartChronyd();
    }

    return ntpConfig;
  }

  /**
   * 把上游时间服务器的地址写入配置文件
   *
   * @param ntpServer 上游时间服务器
   * @return boolean 配置文件是否写入，只有配置变化时才做写入操作。配置文件不变时，后续的重启逻辑可以不执行
   * @author spike.wang
   * @date 2022/6/8 11:06
   */
  private boolean writeConfigFile(String ntpServer) throws IOException {
    //准备根据配置模板生成配置文件

    // 最多只能配置5个NTP服务器
    List<String> ntpServerList = CharSequenceUtil.split(ntpServer, ",").stream().limit(5).toList();

    // 生成server配置
    StringBuilder serverConfigs = new StringBuilder();

    // 第一个服务器
    String firstNtpServerStr = ntpServerList.getFirst();

    // 第一个服务器使用prefer,表示优先使用这个服务器作为时间同步的参考，如果有波动，顺序向下找最优的同步
    serverConfigs.append("server ").append(firstNtpServerStr)
            .append(" prefer minpoll 3 maxpoll 10 iburst\n");


    ntpServerList.stream().skip(1).forEach(netServerStr -> {
      serverConfigs.append("server ").append(netServerStr)
              .append(" minpoll 3 maxpoll 10 iburst\n");
    });


    HashMap<String, String> valueMap = new HashMap<>(1);
    valueMap.put("ntp_server", String.valueOf(serverConfigs));
    valueMap.put("init_step_slew", firstNtpServerStr);
    //值Map生成完毕，可用于替换模板

    Path templatePath = Path.of(this.ntpConfigTemplatePath);
    Path confPath = Path.of(CHRONY_CONF_PATH);

    StringSubstitutor stringSubstitutor = new StringSubstitutor(valueMap);
    //读取Chrony配置模板
    String ntpTemplate = Files.readString(templatePath, StandardCharsets.UTF_8);
    //替换模板中的变量，生成Chrony配置
    String ntpConfFileContent = stringSubstitutor.replace(ntpTemplate);

    log.info("正在生成Chrony配置文件");
    //配置文件旧内容
    String oldNtpConfContent = null;
    if (Files.exists(confPath)) {
      oldNtpConfContent = Files.readString(confPath, StandardCharsets.UTF_8);
    }
    if (CharSequenceUtil.equals(oldNtpConfContent, ntpConfFileContent)) {
      log.info("新旧Chrony配置文件相同，不再更新配置文件");
      //对比新旧Chrony配置文件，如果相同则将来无需重启
      return false;
    }
    //把配置信息写入到/etc/chrony.conf
    Files.writeString(confPath, ntpConfFileContent, StandardCharsets.UTF_8, StandardOpenOption.WRITE,
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

    //把模板文件的权限也复制过去，将来现场可能需要修改配置文件的权限，但又不可能改代码，于是干脆把模板文件的权限复制过去，碰到这种情况直接改模板的权限即可
    PosixFileAttributes fileAttributes = Files.readAttributes(templatePath, PosixFileAttributes.class);
    Set<PosixFilePermission> permissions = fileAttributes.permissions();
    log.info("正在复制Chrony配置文件的权限：{}", PosixFilePermissions.toString(permissions));

    Files.setPosixFilePermissions(confPath, permissions);
    log.info("已成功设置Chrony配置文件的权限");

    log.info("Chrony配置文件已写入结束");

    return true;
  }

  /**
   * 重启chronyd服务
   *
   * @author spike.wang
   * @date 2022/6/8 11:25
   */
  private void restartChronyd() {
    log.info("正在关闭时钟同步服务");
    String ntpsServiceStopResult = RuntimeUtil.execForStr(CMD_STOP_CHRONY);
    log.info("时钟同步服务已关闭。{}", ntpsServiceStopResult);

    //把NTP服务开启并设为开机自启
    log.info("正在开启Chronyd服务");
    RuntimeUtil.execForStr(CMD_START_CHRONY);
    log.info("Chronyd服务已开启");
  }

  /**
   * 立即执行时间同步
   *
   * @return com.dbappsecurity.aas.module.device.ntp.NtpExecuteResult 时间同步执行结果
   * @author spike.wang
   * @date 2022/6/8 11:37
   */
  public NtpExecuteResult execute() {

    // 记录可用的时间同步服务器
    ArrayList<String> usableNtpServer = new ArrayList<>();

    NtpConfig ntpConfig = this.systemConfigService.getConfigBean(NtpConfig.class);
    String ntpServer = ntpConfig.getNtpServer();
    List<String> ntpServerList = Arrays.asList(ntpServer.split(","));
    if (CharSequenceUtil.isBlank(ntpServer) || ntpServerList.isEmpty()) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "时间同步服务器未配置，请先配置后再执行同步");
    }

    ntpServerList.stream()
            .filter(server -> NetUtil.ping(server.trim(), 500))  // 只保留能ping通的服务器
            .forEach(usableNtpServer::add);

    // 如果没有可用的时间同步服务器，则返回错误
    if (CollectionUtil.isEmpty(usableNtpServer)){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "时间同步服务器配置地址无效，请设置有效地址");
    }
    log.info("当前配置的时间同步服务器:{},所有可用时间同步服务器:{}",ntpServerList,usableNtpServer);

    //获取第一个可用的时间同步服务器用于后续同步时间
    String firstUsableNtpServer = usableNtpServer.getFirst();
    log.info("实际使用的时间同步服务器:{}",firstUsableNtpServer);

    String ntpsServiceStopResult = RuntimeUtil.execForStr(CMD_STOP_CHRONY);
    log.info("时钟同步服务已关闭。{}", ntpsServiceStopResult);

    long startNanoTime = System.nanoTime();
    String chronydSyncResult = RuntimeUtil.execForStr("chronyd", "-q", "server " + firstUsableNtpServer + " iburst");
    long endNanoTime = System.nanoTime();

    //把NTP服务开启并设为开机自启
    log.info("正在开启Chronyd服务");
    RuntimeUtil.execForStr(CMD_START_CHRONY);
    log.info("Chronyd服务已开启");

    long costMs = TimeUnit.NANOSECONDS.toMillis(endNanoTime - startNanoTime);
    log.info("chronyd立即同步完成，耗时{}ms，输出：{}", costMs, chronydSyncResult);

    return new NtpExecuteResult()
            .setNtpSyncCost(costMs)
            .setSystemTime(System.currentTimeMillis());
  }

  public static void main(String[] args) {
    System.out.println(NetUtil.ping("1.1.1.1", 500));
  }
}
