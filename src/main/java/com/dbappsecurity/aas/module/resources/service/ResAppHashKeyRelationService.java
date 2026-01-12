package com.dbappsecurity.aas.module.resources.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppHashKeyRelationVO;
import com.dbappsecurity.aas.module.resources.handler.ResAppHashKeyRelationResultHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResAppHashKeyRelationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.GZIPOutputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 应用哈希值与应用ID的管理关系表 服务类
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@Slf4j
@Service
public class ResAppHashKeyRelationService extends ServiceImpl<ResAppHashKeyRelationMapper, ResAppHashKeyRelation> {

  private static final String APP_HASH_KEY_DIR = "/aas/config/json";

  public void getAppHashKeyRelationList() {
    long startMillis = System.currentTimeMillis();
    File aasConfigDir = new File(APP_HASH_KEY_DIR);
    if (!aasConfigDir.exists()) {
      aasConfigDir.mkdirs();
    }
    File outputFile = new File(aasConfigDir, "appHashKeys");

    try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outputFile));
         GZIPOutputStream gzip = new GZIPOutputStream(bos, 65536)) {
      ObjectMapper mapper = new ObjectMapper()
              .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
              .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
      AtomicLong counter = new AtomicLong(0L);
      byte[] newline = System.lineSeparator().getBytes();
      ResAppHashKeyRelationResultHandler relationResultHandler = new ResAppHashKeyRelationResultHandler(
          gzip, mapper, newline, counter);

      // 获取每页数量
      Long countNum = this.baseMapper.findResAppHashKeyRelationCount();
      Integer pageSize = getPageSize(countNum);
      log.info("每页数量：{}，总数量：{}", pageSize, countNum);
      // 处理无父级应用的应用数据 split_src_app_id IS NULL
      List<ResAppHashKeyRelationVO> relationList;
      Long minHashKey = Long.MIN_VALUE;
      while (!(relationList = this.baseMapper.findResAppHashKeyRelationList(minHashKey, pageSize)).isEmpty()) {
        minHashKey = relationList.getLast().getHashKey();
        relationResultHandler.handleResult(relationList);
      }

      // 处理有父级应用的应用数据，但父级应用无对应的hashKey关联关系 split_src_app_id IS NOT NULL
      List<ResAppHashKeyRelationVO> childRelationList;
      Long minChildHashKey = Long.MIN_VALUE;
      while (!(childRelationList = this.baseMapper.findResAppHashKeyRelationWithSrcAppList(minChildHashKey, pageSize)).isEmpty()) {
        minChildHashKey = childRelationList.getLast().getHashKey();
        relationResultHandler.handleResult(childRelationList);
      }

      log.info("成功写入{} 条关联关系到：{}，耗时：{} ms", counter.get(), outputFile.getAbsolutePath(),
              System.currentTimeMillis() - startMillis);
    } catch (IOException e) {
      log.error("文件写入异常", e);
    }
  }

  private Integer getPageSize(Long countNum) {
    // 每页数量默认为10000
    Integer pageSize = 10000;
    // 总数量小于10万，则每页数量为10000
    if (countNum < 100_000) {
      return pageSize;
    }
    // 总数量小于50万，则每页数量为10万
    if (countNum < 500_000) {
      return 100_000;
    }
    // 总数量小于10万，则每页数量为20万
    if (countNum < 1_000_000) {
      return 200_000;
    }
    // 总数量大于100万，则每页数量为50万
    return 500_000;
  }

  /**
   * 清空t_res_app_hash_key_relation表内容
   *
   * @return void
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/15 10:10
   */
  public void truncateResAppHashKeyRelation() {

    this.baseMapper.truncateResAppHashKeyRelation();
    log.info("清空应用哈希值与应用ID的管理关系表数据");
  }

  @Transactional(rollbackFor = Exception.class)
  public int batchInsertOnConflictDoNothing(List<ResAppHashKeyRelation> relationList){
    return this.getBaseMapper().batchInsertOnConflictDoNothing(relationList);
  }


}
