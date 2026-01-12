package com.dbappsecurity.aas.module.resources.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationChildVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationVO;
import com.dbappsecurity.aas.module.resources.mapper.ResAppHashKeyRelationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用哈希值与应用ID的结果处理类
 *
 * @author zhen.li
 * @ClassName ResAppHashKeyRelationResultHandler.java
 * @createTime 2025/7/8 17:17:00
 */
@Slf4j
public class ResAppHashKeyRelationResultHandler {

  private final OutputStream gzip;
  private final ObjectMapper mapper;
  private final byte[] newline;
  private final AtomicLong counter;
  private final Integer writeBatchSize;
  private final ResAppHashKeyRelationMapper resAppHashKeyRelationMapper;

  public ResAppHashKeyRelationResultHandler(OutputStream gzip, ObjectMapper mapper, byte[] newline, AtomicLong counter) {
    this.gzip = gzip;
    this.mapper = mapper;
    this.newline = newline;
    this.counter = counter;
    this.writeBatchSize = SpringUtil.getProperty("app-hashKey.write-size", Integer.class, 10000);
    this.resAppHashKeyRelationMapper = SpringUtil.getBean(ResAppHashKeyRelationMapper.class);
  }

  public void handleResult(List<ResAppHashKeyRelationVO> resAppAppList) {
    for (ResAppHashKeyRelationVO vo : resAppAppList) {
      // 判断当前应用是否包含子节点
      if (vo.getHasChild()) {
        List<ResAppHashKeyRelationChildVO> resAppChildAppList = this.resAppHashKeyRelationMapper.findResAppChildAppList(
            vo.getHashKey());
        if (CollUtil.isNotEmpty(resAppChildAppList)) {
          vo.setSplitAppList(resAppChildAppList);
        }
      }
      try {
        gzip.write(mapper.writeValueAsBytes(vo));
        gzip.write(newline);
        if (counter.incrementAndGet() % writeBatchSize == 0) {
          gzip.flush();
        }
      } catch (IOException e) {
        log.error("写入文件失败", e);
      }
    }
  }

}
