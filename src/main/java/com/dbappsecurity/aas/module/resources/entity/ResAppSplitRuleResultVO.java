package com.dbappsecurity.aas.module.resources.entity;

import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.util.Pair;
import oshi.software.os.linux.LinuxFileSystem;

/**
 * 应用拆分规则修改返回视图类
 *
 * @author stream.shen
 * @ClassName ResAppSplitRuleResultVO.java
 * @createTime 2025/7/7 11:23:00
 */
@Data
@Accessors(chain = true)
public class ResAppSplitRuleResultVO implements Serializable {

  /**
   * 拆分后生成的新应用集合
   */
  private List<ResAppInfo> newAppsAfterSplit;

  /**
   * 已经存在的拆分后的应用集合
   */
  private List<ResAppInfo> existsAppsAfterSplit;

  /**
   * 拆分来源应用ID（父应用ID）
   */
  private String splitSrcAppId;

  @Data
  public static final class ResAppInfo{
    private String appId;
    private String urlPrefix;
  }

}
