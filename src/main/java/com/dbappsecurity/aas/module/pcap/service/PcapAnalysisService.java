package com.dbappsecurity.aas.module.pcap.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Snowflake;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.device.intf.NetworkInterface;
import com.dbappsecurity.aas.module.device.intf.NetworkInterfaceQuery;
import com.dbappsecurity.aas.module.device.intf.NetworkInterfaceService;
import com.dbappsecurity.aas.module.pcap.entity.*;
import com.dbappsecurity.aas.module.pcap.entity.enums.PcapAnalysisStatusEnum;
import com.dbappsecurity.aas.module.pcap.mapper.PcapAnalysisMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * PCAP分析表 服务类
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Slf4j
@Service
public class PcapAnalysisService extends ServiceImpl<PcapAnalysisMapper, PcapAnalysis> {

  private final AppConfig appConfig;

  private final Snowflake snowflake;

  private final Pattern invalidNetworkNamePattern = Pattern.compile("^(veth|docker|virbr|lo|tun|tap).*");
  private final NetworkInterfaceService networkInterfaceService;

  public PcapAnalysisService(AppConfig appConfig, Snowflake snowflake, NetworkInterfaceService networkInterfaceService) {
    this.appConfig = appConfig;
    this.snowflake = snowflake;
    this.networkInterfaceService = networkInterfaceService;
  }

  /**
   * PCAP分析表 分页查询
   *
   * @param query 查询条件
   * @return 分页结果
   */
  public Pages<PcapAnalysisVO> findPcapAnalysisPage(PcapAnalysisQuery query) {
    return Pages.fromMpPage(this.baseMapper.findPcapAnalysisPage(query.getPages().toMpPage(), query));
  }

  /**
   * 开始PCAP分析任务
   *
   * @param pcapAnalysisId PCAP分析ID
   * @return 任务启动结果
   */
  public PcapAnalysisVO createPcapAnalysisTask(Long pcapAnalysisId) {
    boolean updateSuccess = new LambdaUpdateChainWrapper<>(this.baseMapper)
            .set(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.TO_BE_ANALYZED)
            .set(PcapAnalysis::getPcapAnalysisLastAnalysisTime, LocalDateTime.now())
            .set(PcapAnalysis::getPcapAnalysisExecDetail, "")
            .set(PcapAnalysis::getUpdateTime, LocalDateTime.now())
            .eq(PcapAnalysis::getPcapAnalysisId, pcapAnalysisId)
            .ne(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.ANALYZING)
            .update();

    PcapAnalysis pcapAnalysis = this.baseMapper.selectById(pcapAnalysisId);

    if (!updateSuccess) {
      //更新失败
      if (pcapAnalysis == null) {
        //数据库中不存在当前主键ID数据
        throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "4");
      } else {
        //当前数据库中改主键ID数据状态已经是分析中
        throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "5");
      }
    } else {
      EventPublisher.publishEvent(pcapAnalysis);
    }

    return new PcapAnalysisVO(pcapAnalysis);
  }


  /**
   * 创建PCAP分析
   *
   * @param pcapAnalysisDTO PCAP分析表 业务bean对象
   * @return com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisVO
   * @author stream.shen
   * @date 2025/9/16 9:31
   */
  public PcapAnalysisVO createPcapAnalysis(PcapAnalysisDTO pcapAnalysisDTO) {
    String networkPort = pcapAnalysisDTO.getNetworkPort();
    // 检查网口是否可用
    if (invalidNetworkNamePattern.matcher(networkPort).matches()) {
      log.warn("网口名{}疑似回环接口/虚拟网口", networkPort);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "8", networkPort);
    }
    // 获取网口信息
    NetworkInterfaceQuery query = new NetworkInterfaceQuery();
    query.setNetIntfName(networkPort);
    query.setPages(new Pages<>().setCurrentPage(1L).setPageSize(1L));
    Pages<NetworkInterface> networkInterfaceList = networkInterfaceService.getNetworkInterfaceList(query);
    List<NetworkInterface> networkInterfaces = networkInterfaceList.getData();
    // 网口名为模糊查询，还需要判断是否相等而不是包含
    if (CollUtil.isEmpty(networkInterfaces) || !networkInterfaces.getFirst().getNetIntfName().equals(networkPort)) {
      log.warn("网口{}不存在", networkPort);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "9", networkPort);
    }
    NetworkInterface networkInterface = networkInterfaces.getFirst();
    if (!networkInterface.getNetIntfEnable()) {
      log.warn("网口{}被禁用", networkPort);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "10", networkPort);
    }

    Path pcapFileCachePath = Paths.get(pcapAnalysisDTO.getPcapAnalysisFilePath());
    Long pcapAnalysisId = this.snowflake.nextId();
    Path pcapFileSinkPath = Paths.get(this.appConfig.getPcapManage().getPath(), pcapAnalysisId.toString());

    PcapAnalysis pcapAnalysis;
    try {
      //检查源文件是否存在
      if (!Files.exists(pcapFileCachePath)) {
        log.warn("PCAP重放-包文件路径不存在-{}", pcapFileCachePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "2");
      }

      // 检查源文件是否为目录
      if (Files.isDirectory(pcapFileCachePath)) {
        log.warn("PCAP重放-包文件路径为目录-{}", pcapFileCachePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "3");
      }

      //校验新pcap加历史已存在pcap包的总量是否超过上限
      long pcapFileMaxCapacityByte = this.appConfig.getPcapManage().getPcapFileMaxCapacityGb() * 1024 * 1024 * 1024;
      long usedCapacityByte = new LambdaQueryChainWrapper<>(this.baseMapper)
              .select(PcapAnalysis::getPcapAnalysisFileSizeByte)
              .list().stream().mapToLong(PcapAnalysis::getPcapAnalysisFileSizeByte)
              .sum();
      long remainingCapacityByte = pcapFileMaxCapacityByte - usedCapacityByte;
      long pcapFileCacheByte = Files.size(pcapFileCachePath);
      if (pcapFileCacheByte > remainingCapacityByte) {
        log.warn("PCAP重放-上传pcap大小({}byte)超过剩余容量({}byte)", pcapFileCacheByte, remainingCapacityByte);
        // 临时文件位于临时目录下，需要将目录一同删除
        boolean deleted = FileUtil.del(pcapFileCachePath.getParent());
        throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "6");
      }
      // 确保目标目录存在
      Path targetDir = pcapFileSinkPath.getParent();
      if (targetDir != null && !Files.exists(targetDir)) {
        Files.createDirectories(targetDir);
      }

      //移动文件到永久文件目录
      // 设置移动选项 存在覆盖(不可能存在)、原子移动
      CopyOption[] options = new CopyOption[]{StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE};

      // 执行移动操作
      Files.move(pcapFileCachePath, pcapFileSinkPath, options);
      log.info("PCAP重放-上传缓存pcap包从{}移动到{}成功 ", pcapFileCachePath, pcapFileSinkPath);

      //新增pcap数据行
      pcapAnalysis = PcapAnalysis.createInstance(pcapAnalysisId,
              pcapFileCachePath.getFileName().toString(),
              pcapFileSinkPath.toString(), Files.size(pcapFileSinkPath),
              networkPort, JSONObject.toJSONString(pcapAnalysisDTO.getSpeed()));
      this.getBaseMapper().insert(pcapAnalysis);

      //主动触发pcap重放执行
      EventPublisher.publishEvent(pcapAnalysis);

    } catch (ServiceException e) {
      throw e;
    } catch (Exception e) {
      log.error("PCAP重放-创建PCAP分析未知异常", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "1");
    } finally {
      //删除缓存文件(冗余步骤)
      boolean deleted = FileUtil.del(pcapFileCachePath.getParent());
    }

    PcapAnalysisVO vo = new PcapAnalysisVO();
    BeanUtils.copyProperties(pcapAnalysis, vo);
    return vo;
  }

  /**
   * PCAP分析任务批量删除
   *
   * @param pcapAnalysisDeletedDTO PCAP分析任务删除DTO
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.pcap.entity.PcapAnalysis>
   * @throws
   * @author stream.shen
   * @date 2025/9/18 18:53
   */
  public ArrayList<PcapAnalysisVO> deletePcapAnalysisBatch(PcapAnalysisDeletedDTO pcapAnalysisDeletedDTO) {
    List<String> pcapAnalysisIds = pcapAnalysisDeletedDTO.getPcapAnalysisId();
    if (CollectionUtil.isEmpty(pcapAnalysisIds)) {
      return CollectionUtil.newArrayList();
    }

    boolean existsRunning = new LambdaQueryChainWrapper<>(this.baseMapper)
            .eq(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.ANALYZING)
            .in(PcapAnalysis::getPcapAnalysisId, pcapAnalysisIds)
            .exists();

    if (existsRunning) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.PCAP_ERROR, "7");
    }

    List<PcapAnalysis> pcapAnalyses = new LambdaQueryChainWrapper<>(this.baseMapper)
            .ne(PcapAnalysis::getPcapAnalysisStatus, PcapAnalysisStatusEnum.ANALYZING)
            .in(PcapAnalysis::getPcapAnalysisId, pcapAnalysisIds)
            .list();

    this.getBaseMapper().deleteByIds(pcapAnalyses);

    EventPublisher.publishEvent(new PcapAnalysisDeletedEvent(pcapAnalyses));

    return pcapAnalyses.stream().map(PcapAnalysisVO::new).collect(Collectors.toCollection(ArrayList::new));
  }

}