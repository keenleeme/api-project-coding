package com.dbappsecurity.aas.module.data.entity;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据维护任务创建结果
 *
 * @author spike.wang
 * @ClassName DataTaskCreateResultVO.java
 * @createTime 2022/8/8 15:21:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataTaskBatchCreateResultVO implements Serializable {

  /**
   * 执行的数据维护任务列表
   */
  private List<DataTask> dataTaskList;


}
