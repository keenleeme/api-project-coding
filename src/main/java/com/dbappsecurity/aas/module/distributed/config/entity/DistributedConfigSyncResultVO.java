package com.dbappsecurity.aas.module.distributed.config.entity;

import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.json.JSONUtil;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 分布式配置同步结果展示类
 *
 * @author zhen.li
 * @ClassName DistributedConfigSyncResultVO.java
 * @createTime 2023/11/28 10:16:00
 */
@Slf4j
@Data
@Accessors(chain = true)
public class DistributedConfigSyncResultVO implements Callable<DistributedConfigSyncResultVO> {

  /**
   * 节点ID
   */
  private String dmNodeId;

  /**
   * 节点分布式配置同步结果
   */
  private Boolean dmNodeConfigSyncResult;

  /**
   * 下方配置文件绝对路径
   */
  private String absolutePath;

  public DistributedConfigSyncResultVO(String dmNodeId, String absolutePath) {
    this.dmNodeId = dmNodeId;
    this.absolutePath = absolutePath;
  }

  @Override
  public DistributedConfigSyncResultVO call() {
    this.setDmNodeId(dmNodeId);
    this.setDmNodeConfigSyncResult(false);
    log.info("开始给节点-{} 下发配置文件", dmNodeId);
    String[] cmdArray = new String[]{"hcp", "-i", dmNodeId,
        "-f", absolutePath,
        "-a", "CreateConfigSyncImportTask",
        "-d", "{}"};
    if (log.isDebugEnabled()) {
      log.debug("配置下发命令：{}", ArrayUtil.join(cmdArray, " "));
    }
    Process process = RuntimeUtil.exec(cmdArray);
    try {
      String dispatchResult = RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
      log.info("节点导入命令输出：{}", dispatchResult);
      int exitCode = process.waitFor();
      if (exitCode != 0) {
        // hcp的输出的可以提供给客户的有用信息不多，也难以知道是哪个节点失败，这里就最简单的数据传输失败
        log.error("节点-{} 配置数据传输失败", dmNodeId);
      } else {
        String dispatchResultJson = dispatchResult.substring(dispatchResult.indexOf(StrPool.DELIM_START));
        ConfigSyncImportResultVO syncImportResult = JSONUtil.toBean(dispatchResultJson,
            ConfigSyncImportResultVO.class);
        if ("配置导入成功".equals(syncImportResult.getConfigSyncImportResult())) {
          log.info("节点-{} 配置数据传输成功", dmNodeId);
          this.setDmNodeConfigSyncResult(true);
        } else {
          log.info("节点-{} 配置数据传输{}", dmNodeId, syncImportResult.getConfigSyncImportResult());
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("分布式配置下发进程等待被终止，已忽略", e);
    } finally {
      RuntimeUtil.destroy(process);
    }
    return this;
  }
}
