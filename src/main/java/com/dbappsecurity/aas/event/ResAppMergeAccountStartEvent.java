package com.dbappsecurity.aas.event;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用合并中的账号合并开始事件
 *
 * @author spike.wang
 * @ClassName ResAppMergeAccountStartEvent.java
 * @createTime 2024/4/3 13:42:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ResAppMergeAccountStartEvent {

  /**
   * 从哪些应用合并
   */
  private Collection<String> fromAppIds;

  /**
   * 合并到哪个应用
   */
  private String toAppId;


  /**
   * 合并期间涉及到的所有的应用ID列表，包括来源和目的
   *
   * @return java.util.Collection<java.lang.String> 合并期间涉及到的所有的应用ID列表
   *
   * @author spike.wang
   * @date 2024/4/3 14:38
   */
  public Collection<String> getAllAppIdList() {
    List<String> allAppIdList = new ArrayList<>(this.fromAppIds);
    allAppIdList.add(toAppId);

    return allAppIdList;
  }

}
