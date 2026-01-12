package com.dbappsecurity.aas.module.data.task;

import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 数据执行器注册中心
 *
 * @author spike.wang
 * @ClassName DataTaskExecutorRegistry.java
 * @createTime 2022/8/4 20:52:00
 */
@Slf4j
@Component
public class DataTaskExecutorRegistry {

  /**
   * 任务类型和处理器之间的对应关系
   */
  private final Map<DataTaskTypeEnum, IDataTaskExecuteService> dataTaskTypeMapping;

  public DataTaskExecutorRegistry(List<IDataTaskExecuteService> dataTaskExecuteServices) {
    this.dataTaskTypeMapping = dataTaskExecuteServices.stream()
        .collect(Collectors.toMap(IDataTaskExecuteService::getSupportTaskType, Function.identity()));

  }

  /**
   * 根据任务类型，获取可以处理的处理器
   *
   * @param dataTaskType 任务类型
   *
   * @return com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService 任务处理器
   *
   * @author spike.wang
   * @date 2022/8/9 11:04
   */
  public IDataTaskExecuteService getByTaskType(DataTaskTypeEnum dataTaskType) {
    return this.dataTaskTypeMapping.get(dataTaskType);
  }
}
