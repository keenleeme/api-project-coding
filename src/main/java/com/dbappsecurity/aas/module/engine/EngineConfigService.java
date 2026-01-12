package com.dbappsecurity.aas.module.engine;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.EngineManagementConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 引擎配置服务
 *
 * @author spike.wang
 * @ClassName EngineConfigService.java
 * @createTime 2022/11/29 17:18:00
 */
@Slf4j
@Service
public class EngineConfigService {


  private final SystemConfigService systemConfigService;


  private final EngineManagementConfig engineManagementConfig;

  private final KafkaSender kafkaSender;


  public EngineConfigService(SystemConfigService systemConfigService, AppConfig appConfig, KafkaSender kafkaSender) {
    this.systemConfigService = systemConfigService;
    this.engineManagementConfig = appConfig.getEngineManagement();
    this.kafkaSender = kafkaSender;
  }


  /**
   * 程序启动时把流量接收配置写入后台引擎文件。一般情况下此时后台引擎还未启动，所以不必重启后台引擎
   *
   * @author spike.wang
   * @date 2022/11/30 20:40
   */
  @EventListener(ApplicationStartedEvent.class)
  public void writeTrafficReceivingConfigFileOnly() {
    try {
      TrafficReceivingConfig trafficReceivingConfig = this.getTrafficReceivingConfig();
      this.writeTrafficReceivingConfig(trafficReceivingConfig);
    } catch (Exception e) {
      log.warn("把流量接收配置写入引擎文件失败，可能导致升级之后配置无法恢复，已忽略", e);
    }
  }


  /**
   * 查询流量接收配置
   *
   * @return com.dbappsecurity.aas.module.engine.TrafficReceivingConfig 查询到的流量接收配置
   *
   * @author spike.wang
   * @date 2022/11/30 9:38
   */
  public TrafficReceivingConfig getTrafficReceivingConfig() {
    return this.systemConfigService.getConfigBean(TrafficReceivingConfig.class);
  }

  /**
   * 更新流量接收配置，写入配置文件并重启引擎。此方法不加事务，因为写入文件失败和重启失败目前没有很好的回滚机制。
   *
   * @param trafficReceivingConfig 待更新的流量接收配置
   *
   * @return com.dbappsecurity.aas.module.engine.TrafficReceivingConfig 更新后的流量接收配置
   *
   * @author spike.wang
   * @date 2022/11/30 9:39
   */
  public synchronized TrafficReceivingConfig updateTrafficReceivingConfig(
      TrafficReceivingConfig trafficReceivingConfig) {
    this.systemConfigService.updateByConfigBean(trafficReceivingConfig);

    try {
      //把流量接收配置写入配置文件
      this.writeTrafficReceivingConfig(trafficReceivingConfig);
    } catch (Exception e) {
      log.warn("流量接收配置写入配置文件失败", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.ENGINE_CONFIG_UPDATE_FAILED, e);
    }

    try {
      //重启后台引擎
      this.restartEngine();
    } catch (InterruptedException e) {
      log.warn("等待引擎重启时被中断，已忽略", e);
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      log.warn("后台引擎重启失败", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.ENGINE_CONFIG_UPDATE_FAILED, e);
    }

    try {
      //重启kafka-native
      this.restartKafkaNative();
    } catch (InterruptedException e) {
      log.warn("等待kafka-native重启时被中断，已忽略", e);
      Thread.currentThread().interrupt();
    } catch (Exception e){
      log.warn("kafka-native重启失败",e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LOG_DOCKING_CONFIG_UPDATE_FAILED, e);
    }

    return trafficReceivingConfig;
  }

  public Integer getLogDockingEnable(){
    TrafficReceivingConfig trafficReceivingConfig = systemConfigService.getConfigBean(TrafficReceivingConfig.class);
    return trafficReceivingConfig.getLogDockingEnable();
  }

  /**
   * 把流量接收配置写入后台配置文件。从配置文件中找到对应的配置行，替换配置值，保留注释和缩进。如果配置文件中不存在这些配置项，则往后追加。
   *
   * @param trafficReceivingConfig 待写入的流量接收配置
   *
   * @throws IOException 文件写入失败
   * @author spike.wang
   * @date 2022/11/30 9:45
   */
  private void writeTrafficReceivingConfig(TrafficReceivingConfig trafficReceivingConfig) throws IOException {
    //后台配置文件路径
    String engRunConfigFile = this.engineManagementConfig.getEngRunConfigFile();
    Path engRunConfigPath = Path.of(engRunConfigFile);
    if (!Files.exists(engRunConfigPath)) {
      //引擎配置文件不存在，一般不可能出现，但将来也许需要考虑引擎分离的情况，所以这里不报错
      log.warn("引擎配置文件{}不存在，无法写入流量接收配置", engRunConfigPath);
      return;
    }

    //从文件中读取到的所有配置行
    List<String> configLines = Files.readAllLines(engRunConfigPath, StandardCharsets.UTF_8);
    //待更新的配置key：镜像流量是否接收
    String flowMirroringKey = this.engineManagementConfig.getFlowMirroringKey();
    //待更新的配置key：agent流量是否接收
    String agentReceivingKey = this.engineManagementConfig.getAgentReceivingKey();
    //待更新的配置key：是否接收第三日志key
    String  logDockingKey = this.engineManagementConfig.getLogDockingKey();
    //镜像流量配置是否已经替换过，如果没有，则后面会追加
    boolean flowMirroringConfigReplaced = false;
    //agent流量配置是否已经替换过，如果没有，则后面会追加
    boolean agentReceivingConfigReplaced = false;
    //是否接收第三日志配置是否已经替换过，如果没有，则后面会追加
    boolean logDockingConfigReplaced = false;
    //获取配置行列表的迭代器，准备一行一行遍历并替换对应的值
    ListIterator<String> configListIterator = configLines.listIterator();
    while (configListIterator.hasNext()) {
      //单行配置，配置的格式：key value #注释，此配置如果匹配到对应的key，则会被替换对应的value
      String configLine = configListIterator.next();
      //配置去除开头的空格，便于后续逻辑处理
      String configLineTrim = CharSequenceUtil.trimStart(configLine);
      if (configLineTrim.startsWith(flowMirroringKey)) {
        //匹配到接收流量镜像配置
        //生成新的配置值
        String newValue = String.valueOf(trafficReceivingConfig.getFlowMirroringEnable());
        //组装配置key、配置值、空格、注释，生成新的配置项
        configLine = this.concatNewConfigLine(configLineTrim, flowMirroringKey, newValue);
        //流量镜像配置项已经被替换，后面不再单独处理流量镜像相关配置
        flowMirroringConfigReplaced = true;
        log.info("已替换配置行：{}", configLine);
      } else if (configLineTrim.startsWith(agentReceivingKey)) {
        //匹配到agent流量接收配置
        //生成新的配置值
        String newValue = String.valueOf(trafficReceivingConfig.getAgentReceivingEnable());
        //组装配置key、配置值、空格、注释，生成新的配置项
        configLine = this.concatNewConfigLine(configLineTrim, agentReceivingKey, newValue);
        //agent流量配置项已经被替换，后面不再单独agent流量相关配置
        agentReceivingConfigReplaced = true;
        log.info("已替换配置行：{}", configLine);
      }else if(configLineTrim.startsWith(logDockingKey)){
        //匹配到是否接收第三日志配置
        String newValue = String.valueOf(trafficReceivingConfig.getLogDockingEnable2TrueFalse());
        configLine = this.concatNewConfigLine(configLineTrim, logDockingKey, newValue);
        logDockingConfigReplaced = true;
        log.info("已替换配置行：{}", configLine);
      }
      //把替换后的配置行更新到迭代器对应的列表中
      configListIterator.set(configLine);
    }
    if (!flowMirroringConfigReplaced) {
      //不存在流量接收配置行，生成一条并追加到末尾
      String configLine = flowMirroringKey + trafficReceivingConfig.getFlowMirroringEnable();
      configLines.add(configLine);
      log.info("已插入配置行：{}", configLine);
    }
    if (!agentReceivingConfigReplaced) {
      //不存在agent接收配置行，生成一条并追加到末尾
      String configLine = agentReceivingKey + trafficReceivingConfig.getAgentReceivingEnable();
      configLines.add(configLine);
      log.info("已插入配置行：{}", configLine);
    }
    if (!logDockingConfigReplaced) {
      //不存在流量接收配置行，生成一条并追加到末尾
      String configLine = logDockingKey + trafficReceivingConfig.getLogDockingEnable2TrueFalse();
      configLines.add(configLine);
      log.info("已插入配置行：{}", configLine);
    }
    //把更新后的配置内容写入文件，替换已有的文件
    Files.write(engRunConfigPath, configLines, StandardCharsets.UTF_8, StandardOpenOption.WRITE,
        StandardOpenOption.TRUNCATE_EXISTING);
    log.info("已写入配置文件：{}", engRunConfigPath);
  }

  /**
   * 根据已有的配置行和新的配置值，组装新的配置行，组装时，保留注释和空格
   *
   * @param oldConfigLine  已有的配置行，格式：配置键 配置值   #注释
   * @param configKey      配置键
   * @param newConfigValue 新的配置值
   *
   * @return java.lang.String 替换了配置值之后组装的新的配置行
   *
   * @author spike.wang
   * @date 2022/11/30 10:12
   */
  private String concatNewConfigLine(String oldConfigLine, String configKey, String newConfigValue) {
    //注释符号的位置，如果有多个，取第一个，此位置后面的字符军任务是注释
    int commentIndex = oldConfigLine.indexOf('#');
    //注释文字，取#号及之后的所有文字
    String commentWords = commentIndex < 0 ? "" : oldConfigLine.substring(commentIndex);
    //配置值部分的结尾索引，配置值中可能会有大量空格
    int valueEndIndex = commentIndex < 0 ? oldConfigLine.length() : commentIndex;
    //配置值文字及空格。配置行中，除掉配置键和注释，中间部分均认为是配置值
    String valueAndSpaceWords = oldConfigLine.substring(configKey.length(), valueEndIndex);

    //准备构建新的配置值，保留空格
    char[] valueAndSpaceChars = new char[Math.max(valueAndSpaceWords.length(), newConfigValue.length())];
    //外界传入的新的配置值，转为char数组，便于后续copy
    char[] newConfigValueChars = newConfigValue.toCharArray();

    ArrayUtil.copy(newConfigValueChars, valueAndSpaceChars, newConfigValueChars.length);
    Arrays.fill(valueAndSpaceChars, newConfigValueChars.length, valueAndSpaceChars.length, ' ');

    return configKey + String.valueOf(valueAndSpaceChars) + commentWords;
  }

  /**
   * 重启后台引擎
   *
   * @throws IOException 引擎重启命令调用失败
   * @author spike.wang
   * @date 2022/11/30 10:59
   */
  private void restartEngine() throws InterruptedException, IOException {
    String engineRestartCmd = this.engineManagementConfig.getEngineRestartCmd();
    Process process = new ProcessBuilder("sh", "-c", engineRestartCmd)
        //此进程会启动子进程，而且启动出来的子进程会继承父进程的输出，所以输出流永不会关闭，
        //所以没法通过“读取并等待输出流关闭”的方法等待进程退出，所以干脆扔掉输出
        .redirectOutput(Redirect.DISCARD)
        .redirectError(Redirect.DISCARD)
        .start();

    int exitCode = process.waitFor();
    log.info("已重启引擎，退出码{}", exitCode);
  }

  private void restartKafkaNative() throws InterruptedException, IOException {
    Process process = new ProcessBuilder("sh", "-c", "service kafka-native restart")
        //此进程会启动子进程，而且启动出来的子进程会继承父进程的输出，所以输出流永不会关闭，
        //所以没法通过“读取并等待输出流关闭”的方法等待进程退出，所以干脆扔掉输出
        .redirectOutput(Redirect.DISCARD)
        .redirectError(Redirect.DISCARD)
        .start();

    int exitCode = process.waitFor();
    log.info("已重启kafka-native，退出码{}", exitCode);
  }


}
