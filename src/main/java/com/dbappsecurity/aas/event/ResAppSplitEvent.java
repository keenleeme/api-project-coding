package com.dbappsecurity.aas.event;

import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRuleResultVO;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用资源拆分事件
 *
 * @author stream.shen
 * @ClassName ResAppSplitEvent.java
 * @createTime 2025/7/9 15:44:00
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class ResAppSplitEvent {

  /**
   * 应用拆分规则表达式
   */
  private String appSplitRuleCondition;

  private ResApp currentResApp;

  /**
   * 拆分来源应用资源
   */
  private ResApp srcResApp;

  /**
   * 拆分后的应用名称
   */
  private String appName;

  /**
   * 拆分后的应用状态
   */
  private ResStatusEnum appStatus;

  /**
   * 当前配置实际需要新增到PG数据库的应用资源集合
   */
  private List<ResApp> newSplitApps;

  /**
   * 应用拆分规则修改返回视图类(用于构建应用拆分记录详情)
   */
  private ResAppSplitRuleResultVO resAppSplitRuleResultVO;

}
