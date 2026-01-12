package com.dbappsecurity.aas.module.system.tcpdump.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.TcpdumpConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.device.intf.NetworkInterface;
import com.dbappsecurity.aas.module.device.intf.NetworkInterfaceQuery;
import com.dbappsecurity.aas.module.device.intf.NetworkInterfaceService;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpList;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListBO;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListQuery;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListVo;
import com.dbappsecurity.aas.module.system.tcpdump.enums.TcpDumpTaskStatus;
import com.dbappsecurity.aas.module.system.tcpdump.mapper.TcpdumpListMapper;
import com.dbappsecurity.aas.utils.CmdUtil;
import com.dbappsecurity.aas.utils.DataMaintenanceUtil;
import com.dbappsecurity.aas.utils.ShellParamCheckUtil;
import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * tcpdump列表服务类
 *
 * @author zhen.li
 * @createTime 2025/9/18 20:15
 */
@Slf4j
@Service
public class TcpdumpListService extends ServiceImpl<TcpdumpListMapper, TcpdumpList> {

  private static final String SPACE = " ";

  private final ShellService shellService;
  private final NetworkInterfaceService networkInterfaceService;
  // 任务并发信号量
  private final Semaphore TCPDUMP_SEMAPHORE;
  // 抓包文件路径
  private final String TCPDUMP_FILE_PATH;
  // 文件保留时长
  private final Integer FILE_RETENTION_DURATION;
  // 最大抓包时长(秒)
  private final Integer MAX_CAPTURE_DURATION;
  // 最大抓包文件大小(MB)
  private final Integer MAX_CAPTURE_FILE_SIZE;
  private final TcpdumpConfig tcpdumpConfig;
  // 抓包任务线程构造器
  private final Thread.Builder.OfVirtual tcpdumpTaskThreadBuilder = Thread.ofVirtual();
  private Integer BLOCK_SIZE = 1024;

  public TcpdumpListService(ShellService shellService, NetworkInterfaceService networkInterfaceService, AppConfig appConfig) {
    this.shellService = shellService;
    this.networkInterfaceService = networkInterfaceService;
    this.TCPDUMP_SEMAPHORE = new Semaphore(appConfig.getTcpdump().getConcurrency());
    this.TCPDUMP_FILE_PATH = appConfig.getTcpdump().getTcpdumpFilePath();
    this.FILE_RETENTION_DURATION = appConfig.getTcpdump().getFileRetentionDuration();
    this.MAX_CAPTURE_DURATION = appConfig.getTcpdump().getMaxCaptureDuration();
    this.MAX_CAPTURE_FILE_SIZE = appConfig.getTcpdump().getMaxCaptureFileSize();
    this.tcpdumpConfig = appConfig.getTcpdump();
    final File testFile = new File(TCPDUMP_FILE_PATH, "/test.bin");
    try {
      boolean mkdirs = testFile.getParentFile().mkdirs();
      CmdUtil.execute("bash", "-c", "(ulimit -f 1 && dd if=/dev/zero of=" + testFile.getAbsolutePath() + " bs=1M count=2)");
      // 限制1blocks创建文件测试，计算1block的大小，防止不同系统标准不同导致文件大小限制不准确
      BLOCK_SIZE = (int)DataMaintenanceUtil.size(testFile);
      log.info("ulimit BLOCK_SIZE:{}", BLOCK_SIZE);
    } finally {
      FileUtils.deleteQuietly(testFile);
    }
  }

  private String getTcpdumpFileMd5(File file, String fileName) {
    String md5Sum = CmdUtil.executeShell(file, "md5sum", fileName);
    if (StrUtil.isNotEmpty(md5Sum) && md5Sum.contains(fileName)) {
      return md5Sum.split(" ")[0];
    }
    return "";
  }

  /**
   * 服务启动直接将抓包列表中状态为“未完成”更新为“完成”
   *
   * @author zhen.li
   * @date 2025/9/22 10:45
   */
  @EventListener(ApplicationStartedEvent.class)
  public void updateTcpdumpListStatus() {
    QueryWrapper<TcpdumpList> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(TcpdumpList.STATUS, TcpDumpTaskStatus.RUNNING);
    List<TcpdumpList> tcpdumpList = this.list();

    if (CollUtil.isNotEmpty(tcpdumpList)) {
      // 检查抓包目录是否存在
      File file = new File(TCPDUMP_FILE_PATH);
      if (!file.exists()) {
        boolean mkdirs = file.mkdirs();
        if (!mkdirs) {
          log.warn("创建抓包目录失败");
        }
      }

      Map<Integer, List<TcpdumpList>> statusTcpdumpListMap = tcpdumpList.stream().collect(Collectors.groupingBy(TcpdumpList::getStatus));

      // 遍历未完成的抓包任务
      for (TcpdumpList tcpdump : statusTcpdumpListMap.get(TcpDumpTaskStatus.RUNNING.getCode())) {
        String fileName = tcpdump.getFileName();
        if (StrUtil.isNotEmpty(fileName)) {
          // 根据文件名判断抓包任务是否完成
          String cmd = "ps -ef | grep " + fileName + " | grep timeout | grep -v grep | awk '{print $2}'";
          String[] cmdArray = new String[]{"sh", "-c", cmd};
          String result = CmdUtil.executeShell(file, cmdArray);
          // 执行结果为空，表示抓包任务“完成”
          if (StrUtil.isEmpty(result)) {
            tcpdump.setStatus(TcpDumpTaskStatus.COMPLETED.getCode());
            File tcpdumpFile = new File(TCPDUMP_FILE_PATH, fileName);
            if (!tcpdumpFile.exists()) {
              // 文件不存在的直接更新为“完成”
              this.updateById(tcpdump);
              continue;
            }
            // 计算文件MD5
            String fileMd5 = getTcpdumpFileMd5(file, fileName);
            tcpdump.setMd5(fileMd5);
            // 计算文件大小
            String fileSize = DataMaintenanceUtil.byte2unit(DataMaintenanceUtil.size(tcpdumpFile));
            tcpdump.setSize(fileSize);
            this.updateById(tcpdump);
          }
        }
      }

      // 将等待中的任务放入任务队列
      List<TcpdumpList> waitingList = statusTcpdumpListMap.get(TcpDumpTaskStatus.WAITING.getCode());
      if (waitingList != null) {
        for (TcpdumpList task : waitingList) {
          // 尝试处理等待中的任务
          handleTask(task);
        }
      }
    }
  }

  /**
   * 获取抓包文件信息列表
   *
   * @param query 查询参数
   * @return com.dbappsecurity.utils.entity.Pages<java.util.List < * com.dbappsecurity.audit.module.system.debug.tcpdump.entity.TcpdumpList>>
   * @author zhen.li
   * @date 2025/9/19 09:50
   */
  public Pages<TcpdumpListVo> getTcpdumpList(TcpdumpListQuery query) {
    Page<TcpdumpListVo> pages = this.baseMapper.selectTcpdumpList(query.getPages().toMpPage(), query);
    for (TcpdumpList tcpdumpList : pages.getRecords()) {
      Integer status = tcpdumpList.getStatus();
      // 只计算状态为“进行中”的“剩余时间”
      if (status == TcpDumpTaskStatus.RUNNING.getCode()) {
        // 跳过掉文件名为空的数据
        String fileName = tcpdumpList.getFileName();
        if (StrUtil.isEmpty(fileName)) {
          continue;
        }

        long tcpdumpDuration = tcpdumpList.getMaxTcpdumpTime() * 1000;
        // 计算开始时间的时间戳
        LocalDateTime localDateTime = tcpdumpList.getStartTime();
        long startTime = localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();

        // 计算剩余多少时间（单位：秒）
        long leftTime = (startTime + tcpdumpDuration - System.currentTimeMillis()) / 1000;
        if (leftTime < 0) {
          leftTime = 0;
        }
        tcpdumpList.setLeftTime(leftTime);
        // 计算文件当前大小
        File file = new File(TCPDUMP_FILE_PATH, fileName);
        tcpdumpList.setSize(DataMaintenanceUtil.byte2unit(DataMaintenanceUtil.size(file)));
      }
    }
    return Pages.fromMpPage(pages);
  }

  /**
   * 创建抓包任务
   *
   * @param bo 抓包任务业务类
   * @author zhen.li
   * @date 2025/9/22 10:43
   */
  public void createTcpdumpTask(TcpdumpListBO bo) {
    Integer maxTcpdumpTime = bo.getMaxTcpdumpTime();
    Integer maxTcpdumpFileSize = bo.getMaxTcpdumpFileSize();
    if (maxTcpdumpTime < 1 || maxTcpdumpTime > MAX_CAPTURE_DURATION) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "最大抓包时长超出有效范围");
    }
    if (maxTcpdumpFileSize < 1 || maxTcpdumpFileSize > MAX_CAPTURE_FILE_SIZE) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "最大文件大小超出有效范围");
    }
    // 校验网口
    ShellParamCheckUtil.checkParam(bo.getNetworkName(), "网口");
    if (StringUtils.isNotEmpty(bo.getFilterString())) {
      // 校验过滤串
      ShellParamCheckUtil.checkParam(bo.getFilterString(), "过滤串");
    }

    // 获取网口信息
    NetworkInterfaceQuery query = new NetworkInterfaceQuery();
    query.setPages(new Pages<>().setCurrentPage(1L).setPageSize(100L));
    Pages<NetworkInterface> networkInterfaceList = networkInterfaceService.getNetworkInterfaceList(query);
    List<NetworkInterface> networkInterfaces = networkInterfaceList.getData();
    if (CollUtil.isEmpty(networkInterfaces)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "暂无网口可用：无法抓包");
    }
    List<String> networkNameList = networkInterfaces.stream().map(NetworkInterface::getNetIntfName).toList();
    if (!networkNameList.contains(bo.getNetworkName())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "网卡名称不存在");
    }
    for (NetworkInterface networkInterface : networkInterfaces) {
      //判断网口名是否存在,若匹配到则跳出循环
      if (bo.getNetworkName().equals(networkInterface.getNetIntfName())) {
        // 判断网口是否被禁用，若禁用则抛出异常
        if (networkInterface.getNetIntfEnable() != null && !networkInterface.getNetIntfEnable()) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "网口被禁用：无法抓包");
        }
        break;
      }
    }

    // 检查tcpdump命令是否存在
    this.checkTcpdumpCmdExist();
    List<String[]> cmdList = Lists.newArrayListWithCapacity(3);
    File filePath = new File(TCPDUMP_FILE_PATH);
    if (!filePath.exists()) {
      boolean mkdirSuccess = filePath.mkdirs();
      if (!mkdirSuccess) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "创建抓包目录失败");
      }
    }

    try {
      // 保存“等待中”状态任务到数据库
      TcpdumpList tcpdumpList = new TcpdumpList();
      tcpdumpList.setStatus(TcpDumpTaskStatus.WAITING.getCode());
      tcpdumpList.setNetworkName(bo.getNetworkName());
      tcpdumpList.setFilterString(bo.getFilterString());
      tcpdumpList.setMaxTcpdumpTime((long) maxTcpdumpTime);
      tcpdumpList.setMaxTcpdumpFileSize((long) maxTcpdumpFileSize);
      // 把抓包任务保存到数据库中
      super.save(tcpdumpList);
      // 尝试执行任务
      handleTask(tcpdumpList);
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "新增抓包任务失败");
    }
  }

  /**
   * 任务处理
   *
   * @author yunke.cao
   * @date 2025/9/24 15:27
   */
  private void handleTask(TcpdumpList task) {
    // 开启任务
    try {
      tcpdumpTaskThreadBuilder.name("tcpdump-task").start(() -> {
        try {
          // 阻塞获取执行许可
          TCPDUMP_SEMAPHORE.acquire();
          // 修改任务状态为“进行中”
          // 组装抓包文件名称
          File filePath = new File(TCPDUMP_FILE_PATH);
          String fileName = "tcpdump_" + task.getNetworkName() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm_ss")) + "_mt_" + task.getMaxTcpdumpTime() + "s_" + task.getMaxTcpdumpFileSize() + "m.pcap";
          log.debug("fileName[{}]", fileName);
          String[] touchFileCmd = new String[]{"touch", fileName};
          shellService.executeShellSync(filePath, touchFileCmd);

          task.setFileName(fileName);
          task.setStatus(TcpDumpTaskStatus.RUNNING.getCode());
          task.setSize("0M");
          task.setStartTime(LocalDateTime.now());
          // 把抓包任务保存到数据库中
          super.updateById(task);

          // 执行抓包
          executeTcpdump(task);
          // 计算文件MD5
          String md5 = getTcpdumpFileMd5(new File(TCPDUMP_FILE_PATH), fileName);
          task.setMd5(md5);
          // 计算文件当前大小
          File file = new File(TCPDUMP_FILE_PATH, fileName);
          task.setSize(DataMaintenanceUtil.byte2unit(DataMaintenanceUtil.size(file)));
          // 更新完成状态
          task.setStatus(TcpDumpTaskStatus.COMPLETED.getCode());
          // 跟据id和状态更新任务信息，进更新进行中的任务，防止已停止的任务被覆盖
          UpdateWrapper<TcpdumpList> updateWrapper = new UpdateWrapper<>();
          updateWrapper.eq("id", task.getId());
          updateWrapper.eq("status", TcpDumpTaskStatus.RUNNING.getCode());
          super.update(task, updateWrapper);
        } catch (Throwable e) {
          task.setStatus(TcpDumpTaskStatus.FAILED.getCode());
          log.error("TCPDUMP任务执行异常", e);
          super.updateById(task);
          Thread.currentThread().interrupt();
        } finally {
          TCPDUMP_SEMAPHORE.release();
        }
      });
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "新增抓包任务失败");
    }
  }

  /**
   * 执行抓包
   *
   * @param task 抓包任务参数
   * @author yunke.cao
   * @date 2025/9/24 16:44
   */
  private void executeTcpdump(TcpdumpList task) {
    log.info("start tcpdump task");
    String tcpdumpRunSh = this.tcpdumpConfig.getTcpdumpRunSh();
    String networkName = task.getNetworkName();
    String ulimitBlockSize = String.valueOf(task.getMaxTcpdumpFileSize() * 1024 * 1024 / BLOCK_SIZE);
    String maxTimeSecond = String.valueOf(task.getMaxTcpdumpTime());
    String filePath = this.tcpdumpConfig.getTcpdumpFilePath();
    String fileName = task.getFileName();
    String filterExpression = task.getFilterString();
    if (filterExpression == null) {
      filterExpression = "";
    }

    // net_if_name="$1"
    // max_block_size="$2"
    // max_time_second="$3"
    // pcap_path="$4"
    // pcap_name="$5"
    // filter_expression="$6"
    String[] cmd = new String[]{"/bin/bash", tcpdumpRunSh,
        networkName, ulimitBlockSize, maxTimeSecond, filePath, fileName, filterExpression};
    log.info("开始执行tcpdump抓包，命令：{}", Arrays.toString(cmd));
    CmdUtil.execute(cmd);
  }

  /**
   * 根据ID列表获取要删除的抓包任务列表
   *
   * @param tcpdumpListId ID列表
   * @return java.util.List<com.dbappsecurity.audit.module.system.debug.tcpdump.entity.TcpdumpList>
   * @author zhen.li
   * @date 2025/9/22 10:42
   */
  private List<TcpdumpList> getRemoveListByIdList(String tcpdumpListId) {
    List<String> idList = StrUtil.split(tcpdumpListId, StrPool.COMMA);
    QueryWrapper<TcpdumpList> queryWrapper = new QueryWrapper<>();
    queryWrapper.in(TcpdumpList.ID, idList);
    return this.list(queryWrapper);
  }

  /**
   * 批量删除抓包文件
   *
   * @param idList id列表
   * @author zhen.li
   * @date 2025/9/22 10:41
   */
  public void deleteTcpdumpFile(String idList) {
    List<TcpdumpList> removeFileList = getRemoveListByIdList(idList);
    for (TcpdumpList tcpdumpList : removeFileList) {
      String fileName = tcpdumpList.getFileName();
      // 停止抓包进程
      killTcpdumpProcess(fileName);
      if (StrUtil.isNotEmpty(fileName)) {
        // 删除文件
        FileUtils.deleteQuietly(new File(TCPDUMP_FILE_PATH, fileName));
        // 删除数据库记录
        deleteTcpdumpTask(fileName);
      }
      // TODO 如果是运行中的任务，是否需要手动释放信号量
    }
  }

  private void checkTcpdumpCmdExist() {
    StringBuilder cmdResult = new StringBuilder();
    ProcessBuilder processBuilder = new ProcessBuilder("/usr/bin/which", "tcpdump");
    int exitValue = -1;
    try {
      Process process = processBuilder.start();
      final BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
      String line;

      while ((line = reader.readLine()) != null) {
        cmdResult.append(line);
      }
      process.waitFor();
      exitValue = process.exitValue();
      log.info("check tcpdump cmd result - {}, exitValue - {}", cmdResult.toString(), exitValue);
    } catch (IOException | InterruptedException e) {
      log.warn("check tcpdump cmd error - {}", e.getMessage());
    }
    if (exitValue != 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "tcpdump 命令不存在");
    }
  }

  /**
   * 更新指定抓包任务
   *
   * @param tcpdumpList 抓包任务实体类
   * @author jia.dong
   * @date 2019-09-19 14:14
   */
  public void updateTcpdumpTask(TcpdumpList tcpdumpList) {
    QueryWrapper<TcpdumpList> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(TcpdumpList.FILE_NAME, tcpdumpList.getFileName());
    this.update(tcpdumpList, queryWrapper);
  }

  /**
   * 删除指定抓包任务（包括数据包）
   *
   * @param fileName 文件名
   * @author zhen.li
   * @date 2025/9/22 10:40
   */
  private void deleteTcpdumpTask(String fileName) {
    QueryWrapper<TcpdumpList> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(TcpdumpList.FILE_NAME, fileName);
    this.remove(queryWrapper);
  }

  /**
   * 停止抓包任务
   *
   * @param id 抓包任务ID
   * @author yunke.cao
   * @date 2025/9/24 17:07
   */
  public void stopTcpdumpTask(String id) {
    TcpdumpList task = getById(id);
    if (task == null) {
      return;
    }
    killTcpdumpProcess(task.getFileName());
    // 更新抓包任务状态
    task.setStatus(TcpDumpTaskStatus.STOPPED.getCode());
    // 计算文件MD5
    String fileMd5 = getTcpdumpFileMd5(new File(TCPDUMP_FILE_PATH), task.getFileName());
    task.setMd5(fileMd5);
    // 计算文件大小
    String fileSize = DataMaintenanceUtil.byte2unit(DataMaintenanceUtil.size(new File(TCPDUMP_FILE_PATH, task.getFileName())));
    task.setSize(fileSize);
    this.updateById(task);
  }

  /**
   * 杀死抓包进程
   *
   * @param fileName 文件名
   * @author yunke.cao
   * @date 2025/9/24 17:07
   */
  private void killTcpdumpProcess(String fileName) {
    if (StrUtil.isNotEmpty(fileName)) {
      String pid = CmdUtil.execute("bash", "-c", "ps -ef | grep " + fileName + " | grep timeout | awk '{print $2}'");
      if (StrUtil.isNotBlank(pid)) {
        CmdUtil.execute("bash", "-c", "kill -TERM " + pid);
      }
    }
  }

  /**
   * 下载tcpdummp抓包文件
   *
   * @param tcpdumpListId 抓包列表的ID
   * @return com.alibaba.fastjson.JSONObject
   * @author zhen.li
   * @date 2025/9/23 11:13
   */
  public JSONObject downloadTcpdumpFile(String tcpdumpListId) {
    TcpdumpList tcpdumpList = this.baseMapper.selectById(tcpdumpListId);
    if (tcpdumpList == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "tcpdump记录不存在");
    }
    TcpDumpTaskStatus status = TcpDumpTaskStatus.of(tcpdumpList.getStatus());
    if (status != TcpDumpTaskStatus.COMPLETED && status != TcpDumpTaskStatus.STOPPED) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "当前任务" + status.getDesc() + "，无法下载文件");
    }
    // 获取tcpdump文件名
    String fileName = tcpdumpList.getFileName();
    File pcapFile = new File(TCPDUMP_FILE_PATH, fileName);
    if (!FileUtil.exist(pcapFile)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TCPDUMP_LIST_EXCEPTION, "tcpdump文件不存在");
    }

    File downTmpFile = new File(TCPDUMP_FILE_PATH, fileName.replace(".pcap", "_download.pcap"));
    FileUtil.copy(pcapFile, downTmpFile, true);
    JSONObject result = new JSONObject();
    result.put("downloadFilePath", downTmpFile.getAbsoluteFile());
    return result;
  }

  @Scheduled(cron = "#{@appConfig.getTcpdump().getClearExpiredFilesCron()}")
  public void clearExpiredFiles() {
    LocalDateTime now = LocalDateTime.now();
    LocalDateTime endTime = now.plusDays(-FILE_RETENTION_DURATION);
    LambdaQueryWrapper<TcpdumpList> wrapper = Wrappers.<TcpdumpList>lambdaQuery().lt(TcpdumpList::getUpdateTime, endTime).select(TcpdumpList::getId, TcpdumpList::getFileName);
    List<TcpdumpList> list = this.list(wrapper);
    for (TcpdumpList tcpdumpList : list) {
      File file = new File(TCPDUMP_FILE_PATH, tcpdumpList.getFileName());
      FileUtils.deleteQuietly(file);
    }
    // 删除数据库记录
    if (CollectionUtils.isNotEmpty(list)) {
      baseMapper.deleteByIds(list.stream().map(TcpdumpList::getId).collect(Collectors.toList()));
    }
  }
}
