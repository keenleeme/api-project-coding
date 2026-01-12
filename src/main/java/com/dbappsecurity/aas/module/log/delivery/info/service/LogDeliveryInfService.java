package com.dbappsecurity.aas.module.log.delivery.info.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ParsingException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryEvent;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf.LogDeliveryInfTypeEnum;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfBO;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfQuery;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO;
import com.dbappsecurity.aas.module.log.delivery.info.mapper.LogDeliveryInfMapper;
import com.dbappsecurity.aas.module.log.delivery.main.config.KafkaConfigDetail;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask;
import com.dbappsecurity.aas.module.log.delivery.task.mapper.LogDeliveryTaskMapper;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 日志外送接口 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Service
public class LogDeliveryInfService extends ServiceImpl<LogDeliveryInfMapper, LogDeliveryInf> {

  private final LogDeliveryTaskMapper logDeliveryTaskMapper;

  public LogDeliveryInfService(LogDeliveryTaskMapper logDeliveryTaskMapper) {
    this.logDeliveryTaskMapper = logDeliveryTaskMapper;
  }


  /**
   * 新增日志外送接口
   *
   * @param logDeliveryInf 新增日志外送接口实体对象
   *
   * @return com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public LogDeliveryInfBO addLogDeliveryInf(LogDeliveryInfBO logDeliveryInf) {
    this.checkLogDeliveryInfConfig(logDeliveryInf);
    this.baseMapper.insert(logDeliveryInf);
    EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryInf));
    return logDeliveryInf;
  }

  /**
   * 修改日志外送接口
   *
   * @param logDeliveryInf 修改日志外送接口实体对象
   *
   * @return com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public LogDeliveryInfBO updateLogDeliveryInf(LogDeliveryInfBO logDeliveryInf) {
    this.checkLogDeliveryInfConfig(logDeliveryInf);
    this.updateById(logDeliveryInf);
    EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryInf));
    return logDeliveryInf;
  }

  /**
   * 查询日志外送接口列表
   *
   * @param logDeliveryInf 日志外送接口查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public Pages<LogDeliveryInfVO> getLogDeliveryInfPages(LogDeliveryInfQuery logDeliveryInf) {
    Page<LogDeliveryInfVO> page = this.baseMapper.findLogDeliveryInfPage(logDeliveryInf.getPages().toMpPage(),
        logDeliveryInf);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个日志外送接口
   *
   * @param logDeliveryInfId 日志外送接口ID
   *
   * @return com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public LogDeliveryInfVO getLogDeliveryInf(Long logDeliveryInfId) {
    LogDeliveryInfVO logDeliveryInfVO = new LogDeliveryInfVO();
    LogDeliveryInf logDeliveryInf = this.getById(logDeliveryInfId);
    if (ObjectUtil.isNotNull(logDeliveryInf)) {
      BeanUtils.copyProperties(logDeliveryInf, logDeliveryInfVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return logDeliveryInfVO;
  }

  /**
   * 删除日志外送接口
   *
   * @param logDeliveryInfId 日志外送接口ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInfVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public ArrayList<LogDeliveryInfVO> delete(Collection<Long> logDeliveryInfId) {
    if (CollectionUtil.isEmpty(logDeliveryInfId)) {
      return new ArrayList<>(0);
    }
    //判断外送接口是否已经关联外送任务
    boolean isExist = new LambdaQueryChainWrapper<>(logDeliveryTaskMapper).in(
        LogDeliveryTask::getLogDeliveryInfId, logDeliveryInfId).exists();
    if (isExist) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED, "8");
    }
    Wrapper<LogDeliveryInf> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        LogDeliveryInf::getLogDeliveryInfId, logDeliveryInfId).getWrapper();
    List<LogDeliveryInf> logDeliveryInfList = this.baseMapper.selectList(wrapper);
    ArrayList<LogDeliveryInfVO> voList = logDeliveryInfList.stream().map(o -> {
      LogDeliveryInfVO vo = new LogDeliveryInfVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    if (CollectionUtil.isNotEmpty(logDeliveryInfList)) {
      EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryInfList.get(0)));
    }
    return voList;
  }


  /**
   * 检查日志外送接口配置的参数是否正确
   *
   * @param logDeliveryInf 日志外送接口配置
   *
   * @throws ServiceException 接口配置参数校验未通过
   * @author spike.wang
   * @date 2022/9/17 11:33
   */
  private void checkLogDeliveryInfConfig(LogDeliveryInf logDeliveryInf) {
    LogDeliveryInfTypeEnum logDeliveryInfType = logDeliveryInf.getLogDeliveryInfType();
    if (logDeliveryInfType == LogDeliveryInfTypeEnum.KAFKA) {
      this.checkKafkaInfConfig(logDeliveryInf);
    }
  }

  /**
   * 检查kafka配置信息是否正确
   *
   * @param logDeliveryInf 日志外送接口配置
   *
   * @author spike.wang
   * @date 2022/9/17 13:57
   */
  private void checkKafkaInfConfig(LogDeliveryInf logDeliveryInf) {
    String configJson = logDeliveryInf.getLogDeliveryInfConfig();

    if (CharSequenceUtil.isBlank(configJson)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "Kafka节点地址和主题不能为空");
    }
    KafkaConfigDetail kafkaConfigDetail;
    try {
      kafkaConfigDetail = JacksonUtil.readJsonString(configJson, KafkaConfigDetail.class);
    } catch (ParsingException e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, e, "Kafka接口配置信息解析失败");
    }
    String kafkaServers = kafkaConfigDetail.getKafkaServers();
    if (CharSequenceUtil.isBlank(kafkaServers)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED, (Object) "Kafka节点地址不能为空");
    }
    for (String kafkaServer : kafkaServers.split(",")) {
      String[] kafkaServerParts = kafkaServer.split(":", 2);
      if (kafkaServerParts.length != 2) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED,
            (Object) "Kafka节点地址缺少端口。正确格式示例：10.1.1.1:9092,10.1.1.2:9092");
      }
      //ip:port  其中IP不校验IP格式，因为现场可能配域名
      String ip = kafkaServerParts[0];
      if (CharSequenceUtil.isBlank(ip)) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED,
            "Kafka节点地址IP不能为空。正确格式示例：10.1.1.1:9092,10.1.1.2:9092");
      }
      String port = kafkaServerParts[1];
      int portNumber = NumberUtils.toInt(port, 0);
      if (portNumber <= 0 || portNumber > 65535) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_VALIDATION_FAILED,
            "Kafka节点地址端口" + port + "错误，应为1-65535之间的数字。正确格式示例：10.1.1.1:9092,10.1.1.2:9092");
      }
    }
  }

}
