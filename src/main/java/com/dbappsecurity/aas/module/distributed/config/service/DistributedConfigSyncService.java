package com.dbappsecurity.aas.module.distributed.config.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncImportResultVO;
import com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncResultVO;
import com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncVO;
import com.dbappsecurity.aas.module.distributed.node.UserDistributedNodeService;
import com.dbappsecurity.aas.module.distributed.node.UserDistributedNode;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldRefreshEvent;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 分布式配置同步服务
 *
 * @author spike.wang
 * @ClassName DistributedConfigSyncService.java
 * @createTime 2023/8/30 16:53:00
 */
@Slf4j
@Service
public class DistributedConfigSyncService {

  /**
   * 生成的用于导入数据的SQL文件名称
   */
  public static final String IMPORT_SQL_FILE_NAME = "import.sql";

  /**
   * 配置文件加密后的后缀
   */
  public static final String ENCRYPT_SUFFIX = ".enc";

  /**
   * 创建的临时目录的名称前缀
   */
  private static final String TEMP_DIR_PREFIX = "config_sync_";

  /**
   * 当前正在执行的任务信息的引用。如果此引用非空，则说明正在进行同步
   */
  private final AtomicReference<DistributedConfigSyncVO> processingSyncVORef;

  private final ConfigExportService configExportService;

  private final ConfigImportService configImportService;

  private final UserDistributedNodeService userDistributedNodeService;

  private final String cachePath;

  public DistributedConfigSyncService(ConfigExportService configExportService, ConfigImportService configImportService,
      UserDistributedNodeService userDistributedNodeService, AppConfig appConfig) {
    this.configExportService = configExportService;
    this.configImportService = configImportService;
    this.userDistributedNodeService = userDistributedNodeService;
    this.processingSyncVORef = new AtomicReference<>(null);
    this.cachePath = appConfig.getCachePath();
  }

  /**
   * 获取当前同步状态
   *
   * @return com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncVO 当前同步的状态，返回值非空
   *
   * @author spike.wang
   * @date 2023/9/15 15:34
   */
  public DistributedConfigSyncVO getStatus() {
    //获取当前正在进行中的同步对象，如果不存在，则创建一个，说明当前没有在做同步
    DistributedConfigSyncVO distributedConfigSyncVO = this.processingSyncVORef.get();
    if (distributedConfigSyncVO == null) {
      distributedConfigSyncVO = new DistributedConfigSyncVO()
          .setDmConfigSyncStatus(DistributedConfigSyncVO.STATUS_CAN_SYNC)
          .setDmConfigSyncStartTime(null)
          .setDmNodeIds("")
          .setDmNodeNames("")
          .setDmConfigSyncStatusDesc("");
    }

    return distributedConfigSyncVO;
  }

  /**
   * 开始同步
   *
   * @param distributedConfigSyncVO 同步参数，可以用来控制只同步哪几个节点
   *
   * @return com.dbappsecurity.aas.module.distributed.config.entity.DistributedConfigSyncVO 同步结果，包含了同步的节点信息
   *
   * @author spike.wang
   * @date 2023/9/15 15:44
   */
  public ArrayList<DistributedConfigSyncResultVO> startSync(DistributedConfigSyncVO distributedConfigSyncVO) {
    //前端参数，要同步的节点ID，多个ID用逗号隔开。如果为空则代表同步所有节点
    String dmNodeIds = distributedConfigSyncVO.getDmNodeIds();
    DistributedConfigSyncVO configSyncVO = new DistributedConfigSyncVO()
        .setDmConfigSyncStatus(DistributedConfigSyncVO.STATUS_SYNCING)
        .setDmConfigSyncStatusDesc("正在初始化")
        .setDmConfigSyncStartTime(System.currentTimeMillis())
        .setDmNodeIds(dmNodeIds);

    //补充正在同步的节点信息，如节点名称等。如果前端未指定同步信息，则填充所有节点
    this.fillSyncDmNode(configSyncVO);

    //把此信息放入引用，如果放成功，则说明当前任务可以执行。如果没有放成功，则说明已经有另一个对象在里面，说明当前有其他线程正在进行同步
    boolean lockSuccess = this.processingSyncVORef.compareAndSet(null, configSyncVO);
    if (!lockSuccess) {
      //没有放成功，则把另一个任务的对象拿出来，组装报错
      StringBuilder anotherTaskStatus = new StringBuilder("当前有其他同步任务正在进行");
      DistributedConfigSyncVO processingTask = this.processingSyncVORef.get();
      if (processingTask != null) {
        String statusDesc = processingTask.getDmConfigSyncStatusDesc();
        anotherTaskStatus.append("，正在进行中的步骤为：")
            .append(statusDesc);
      }
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED,
          (Object) anotherTaskStatus.toString());
    }

    //本次同步的工作目录
    Path workingDir = null;
    try {
      workingDir = this.createTempDir();
      configSyncVO.setDmConfigSyncStatus("正在导出数据");
      //导出数据库数据，连同待同步的配置文件一起加密打包
      Path exportFile = this.configExportService.exportConfig(workingDir);
      configSyncVO.setDmConfigSyncStatus("正在下发数据");
      //把打包好的文件下发到各个审计节点，并执行导入
      ArrayList<DistributedConfigSyncResultVO> configSyncResultList = this.dispatchSyncFile(exportFile,
          configSyncVO);
      configSyncVO.setDmConfigSyncStatus("正在清理");
      return configSyncResultList;
    } catch (ServiceException e) {
      throw e;
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, e, "配置同步过程中出现异常");
    } finally {
      if (workingDir != null) {
        //下发的文件和导出时的临时文件全在工作目录中，直接一删就删完
        PathUtil.del(workingDir);
      }
      //当前已没有在同步了，把状态释放掉
      this.processingSyncVORef.set(null);
    }
  }

  /**
   * 往同步配置参数中填充节点信息。根据节点ID拉取节点名称，用于回显节点名称，同时对节点做简单的校验，不允许同步到管理节点
   *
   * @param configSyncVO 同步参数配置
   *
   * @author spike.wang
   * @date 2023/9/19 10:38
   */
  public void fillSyncDmNode(DistributedConfigSyncVO configSyncVO) {
    String dmNodeIds = configSyncVO.getDmNodeIds();
    List<UserDistributedNode> nodeList;
    if (CharSequenceUtil.isNotEmpty(dmNodeIds)) {
      //前端传入的节点ID非空，说明是同步部分节点，从节点表中查出这些节点并做校验
      String[] nodeIdArray = dmNodeIds.split(",");
      nodeList = new ArrayList<>(nodeIdArray.length);
      for (String nodeId : nodeIdArray) {
        //从节点表中查出节点，检查是否存在，检查不能为管理节点
        UserDistributedNode node = this.userDistributedNodeService.getById(nodeId);
        if (node == null) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object) ("节点" + nodeId + "不存在"));
        }
        if (UserDistributedNode.NODE_TYPE_MANAGER.equals(node.getNodeType())) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object)
              ("节点" + node.getNodeName() + "非探测器节点，不允许同步"));
        }
        nodeList.add(node);
      }
    } else {
      //没有指定节点列表，则获取所有的审计节点
      nodeList = this.userDistributedNodeService.getWorkerIpNameAll();
    }

    if (nodeList.isEmpty()) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object) "没有待同步的节点");
    }

    //把所有的节点名称拼接起来，用于回显。把所有的节点ID拼接起来，用于后续命令拼接
    StringJoiner idJoiner = new StringJoiner(",");
    StringJoiner nameJoiner = new StringJoiner(",");
    for (UserDistributedNode node : nodeList) {
      idJoiner.add(String.valueOf(node.getNodeId()));
      nameJoiner.add(node.getNodeName());
    }

    configSyncVO.setDmNodeIds(idJoiner.toString())
        .setDmNodeNames(nameJoiner.toString());
  }

  /**
   * 在服务缓存目录下，创建临时目录，用于临时存放配置同步过程中需要的文件
   *
   * @return java.nio.file.Path 创建出来的临时目录，用于存放同步过程中需要的文件
   *
   * @author spike.wang
   * @date 2023/9/19 10:47
   */
  private Path createTempDir() {
    String tempDirName = TEMP_DIR_PREFIX + System.currentTimeMillis();
    Path tempPath = Path.of(this.cachePath, tempDirName);
    //删除已存在的目录，重新创建
    PathUtil.del(tempPath);

    return PathUtil.mkdir(tempPath);
  }

  /**
   * 下发配置文件，并触发节点上的导入
   *
   * @param exportFile   导出的配置文件
   * @param configSyncVO 同步参数，里面包含了节点信息
   *
   * @author spike.wang
   * @date 2023/9/19 10:52
   */
  private ArrayList<DistributedConfigSyncResultVO> dispatchSyncFile(Path exportFile, DistributedConfigSyncVO configSyncVO) {
    ArrayList<DistributedConfigSyncResultVO> configSyncResultList = new ArrayList<>();
    List<String> dmNodeIdList = CollUtil.toList(configSyncVO.getDmNodeIds().split(StrPool.COMMA));
    int size = dmNodeIdList.size();
    ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(size, size, 0L, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new DefaultThreadFactory("distributed-config-sync-threadPool-"));
    List<Future<DistributedConfigSyncResultVO>> futureList = new ArrayList<>();

    String absolutePath = exportFile.toAbsolutePath().toString();
    dmNodeIdList.forEach(dmNodeId -> {
      DistributedConfigSyncResultVO configSyncResult = new DistributedConfigSyncResultVO(dmNodeId, absolutePath);
      Future<DistributedConfigSyncResultVO> future = poolExecutor.submit(configSyncResult);
      futureList.add(future);
    });

    try {
      futureList.forEach(future -> {
        try {
          configSyncResultList.add(future.get());
        } catch (InterruptedException | ExecutionException e) {
          log.error("获取多线程分布式配置下发执行结果异常", e);
        }
      });
    } finally {
      poolExecutor.shutdown();
    }

    return configSyncResultList;
  }

  /**
   * 导入配置文件。配置文件来自于管理节点的配置同步。此接口由内部调用，因此制作简单的并发控制，不做用户体验相关优化。同时只有一个任务在执行，后续任务全部等待。
   *
   * @param filePath 配置文件路径
   *
   * @return com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncImportResultVO 导入结果
   *
   * @author spike.wang
   * @date 2023/9/19 10:59
   */
  public synchronized ConfigSyncImportResultVO importFile(String filePath) {
    Path importFile = Path.of(filePath);
    importFile = importFile.normalize().toAbsolutePath();
    //文件必须以特定后缀结尾，且必须是文件，防止接口被恶意调用
    if (!PathUtil.getName(importFile).endsWith(ENCRYPT_SUFFIX) || !PathUtil.isFile(importFile, false)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object) "导入文件格式错误");
    }

    //开始执行配置导入
    ConfigSyncImportResultVO configSyncImportResultVO = new ConfigSyncImportResultVO();
    //计时，用于计算导入耗时
    long importStartMs = System.currentTimeMillis();
    try {
      this.configImportService.importConfig(importFile);
      configSyncImportResultVO.setConfigSyncImportResult("配置导入成功");
      EventPublisher.publishEventAsync(new SensitiveShieldRefreshEvent());
    } catch (Exception e) {
      log.warn("分布式配置导入失败", e);
      configSyncImportResultVO.setConfigSyncImportResult("失败：" + e.getLocalizedMessage());
      return configSyncImportResultVO;
    } finally {
      long importEndMs = System.currentTimeMillis();
      //计算耗时，用于内部打印
      configSyncImportResultVO.setConfigSyncImportCost(importEndMs - importStartMs);
      PathUtil.del(importFile);
    }

    return configSyncImportResultVO;
  }
}
