package com.dbappsecurity.aas.module.system.monitor.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.system.monitor.annotation.SystemResourceItemKey;
import com.dbappsecurity.aas.module.system.monitor.entity.*;
import com.dbappsecurity.aas.module.system.monitor.entity.*;
import com.dbappsecurity.aas.module.system.monitor.mapper.SystemResourceMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.system.monitor.util.RoundClockUtil;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * system_resource 服务类
 * @author lion.li
 * @createTime 2023/09/15 15:55:00
 */
@Service
public class SystemResourceService extends ServiceImpl<SystemResourceMapper, SystemResource> {

  /**
   * 查询系统资源信息
   * @param param SystemResourceItemParam
   * @return SystemResourceItemDto
   */
  public SystemResourceItemDto listSystemResourceItems(SystemResourceItemParam param) {
    SystemResourceItemDto dto = new SystemResourceItemDto();
    Long startTime = param.getStartTime();
    Long endTime = param.getEndTime();
    //根据原始查询时间，获取时间间隔
    long roundClock = RoundClockUtil.getRoundClockAndIntervalMinutes(startTime, endTime).getLong("roundClock");
    //处理一下开始时间,确保开始时间的第一段是一个完整的时间区间
    long seqStart = startTime / roundClock * roundClock;
    long seqEnd = endTime / roundClock * roundClock + roundClock -1;
    //获取时间集合
    List<Long> timeSequence = RoundClockUtil.generateTimeSequence(seqStart, seqEnd, roundClock);
    //小于3个点，再补一个点,前端显示会好看一些
    if (timeSequence.size() < 3) {
      long tenDigitTimestamp = System.currentTimeMillis() / 1000;
      //不能补到未来的时间
      if (seqEnd + roundClock < tenDigitTimestamp) {
        seqEnd = seqEnd + roundClock;
        timeSequence.add(seqEnd / roundClock * roundClock);
      }
    }
    //查询所有监控项
    List<String> columnAll = getColumnListAll();
    //本次查询的监控项
    List<String> columnList = StringUtils.isEmpty(param.getSystemResourceItemKey()) ? columnAll : new ArrayList<>(Arrays.asList(param.getSystemResourceItemKey().trim().split(",")));
    //判断查询的参数是否完全规范，防止传入数据库没有的字段
    if (!new HashSet<>(columnAll).containsAll(columnList)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "不规范参数传入！！！");
    }
    //处理参数
    dealItemKey(columnList,seqStart,seqEnd);
    //查询处理数据
    for (String item :columnList){
      List<SystemResourceItemValueDto> systemResourceItemValues = this.getBaseMapper().findItem(item,seqStart,seqEnd,roundClock);
      //处理数据
      this.buildTrend(systemResourceItemValues,timeSequence);
      //构建返回对象
      SystemResourceItem systemResourceItem = new SystemResourceItem();
      systemResourceItem.setSystemResourceItemKey(item);
      systemResourceItem.setSystemResourceItemValues(systemResourceItemValues);
      dto.getData().add(systemResourceItem);
    }
    return dto;
  }

  /**
   * 把数据查询的原始趋势结果列表进行聚合,分成时间点
   * @param systemResourceItemValues systemResourceItemValues 数据集
   * @param timeSequence 时间间隔
   */
  private void buildTrend(List<SystemResourceItemValueDto> systemResourceItemValues,List<Long> timeSequence) {
    Map<Long, SystemResourceItemValueDto> datas = systemResourceItemValues.stream()
        .collect(Collectors.toMap(
            SystemResourceItemValueDto::getSystemResourceHistoryClock,
            dto->dto,
            (existingValue, newValue) -> newValue,
            LinkedHashMap::new
        ));
    //没有数据的时间点，默认补null
    timeSequence.forEach(time ->{
      if (!datas.containsKey(time)){
        SystemResourceItemValueDto dto = new SystemResourceItemValueDto();
        dto.setSystemResourceHistoryClock(time);
        dto.setSystemResourceHistoryValueMax(null);
        dto.setSystemResourceHistoryValueAvg(null);
        systemResourceItemValues.add(dto);
      }
    });
    // 对 List 进行排序
    systemResourceItemValues.sort(Comparator.comparingLong(SystemResourceItemValueDto::getSystemResourceHistoryClock));
  }

  /**
   * 查询出所有能查询的列
   * @return List<String> 数据库的列
   */
  private List<String> getColumnListAll() {
    List<String> queryableFields = new ArrayList<>();
    // 获取所有字段
    Field[] fields = getEntityClass().getDeclaredFields();
    for (Field field : fields) {
      // 检查是否有@SystemResourceItem注解
      if (field.isAnnotationPresent(SystemResourceItemKey.class)) {
        SystemResourceItemKey annotation = field.getAnnotation(SystemResourceItemKey.class);
        // 获取字段名
        String fieldName = annotation.column();
        if (annotation.isDefaultQuery()) {
          queryableFields.add(fieldName);
        }
      }
    }
    return queryableFields;
  }

  /**
   * 处理查询的数据项，目前只做一件事，当只查询网卡速率时，带出网卡详细速率
   * @param itemList 查询的数据项
   * @param startTime 开始时间
   * @param endTime 结束时间
   */
  public void dealItemKey(List<String> itemList,long startTime ,long endTime){
    //只查询网卡,则带出详情
    if (itemList.size() == 2 && itemList.contains(SystemResource.NET_SEND_SPEED) && itemList.contains(SystemResource.NET_RECV_SPEED)) {
      //查询出现过的网卡
      ArrayList<String> netNameList = this.getBaseMapper().findNetNameList(startTime,endTime);
      for (String name:netNameList) {
        String sendItem =SystemResource.NET_SEND_SPEED_DETAIL + "['"+name+"']";
        itemList.add(sendItem);
        String recvItem =SystemResource.NET_RECV_SPEED_DETAIL + "['"+name+"']";
        itemList.add(recvItem);
      }
    }
  }

  /**
   * 查询最新的数据
   * @return SystemResource
   */
  public SystemResource getNewSystemResource() {
    QueryWrapper<SystemResource> queryWrapper = new QueryWrapper<>();
    //查询时间
    queryWrapper.orderByDesc(SystemResource.EVENT_TIME);
    //查询1条数据
    queryWrapper.last("LIMIT 1");
    return this.getBaseMapper().selectOne(queryWrapper);
  }
}
