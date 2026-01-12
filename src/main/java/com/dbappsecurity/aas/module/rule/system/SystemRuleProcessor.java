package com.dbappsecurity.aas.module.rule.system;

import cn.hutool.core.io.FileUtil;
import java.io.File;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 系统内置规则处理器
 *
 * @author spike.wang
 * @ClassName SystemRuleProcessor.java
 * @createTime 2022/9/29 14:43:00
 */
@Slf4j
@Component
public class SystemRuleProcessor {

  /**
   * 需要清空内容的内置规则SQL文件。此文件在安装、升级之后，服务启动时会执行，清空所有内置规则。服务启动成功后会清空此文件，避免下次重启时又把内置规则的状态重置掉
   */
  private static final String SYSTEM_RULE_DELETE_FILE = "/aas/rule/system_rule/pre/delete.sql";

  /**
   * SQL文件清空之后，填充的内容。此文件不能为空，否则spring会报错
   */
  private static final String DELETE_FILE_PADDING = "-- 已导入完成并删除\nSELECT 1;";


  @EventListener(ApplicationStartedEvent.class)
  public void truncateDeleteSqlFile() {
    File deleteFile = new File(SYSTEM_RULE_DELETE_FILE);
    long fileSize = FileUtil.size(deleteFile);
    byte[] filePaddingContent = DELETE_FILE_PADDING.getBytes(StandardCharsets.UTF_8);
    if (fileSize > filePaddingContent.length) {
      FileUtil.writeBytes(filePaddingContent, deleteFile);
      log.info("已把内置规则清理SQL文件{}内容清空", SYSTEM_RULE_DELETE_FILE);
    }
  }


}
