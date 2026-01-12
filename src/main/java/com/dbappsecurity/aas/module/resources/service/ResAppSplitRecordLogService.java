package com.dbappsecurity.aas.module.resources.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLog;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSplitRecordLogVO;
import com.dbappsecurity.aas.module.resources.mapper.ResAppSplitRecordLogMapper;
import org.springframework.stereotype.Service;

/**
 *
 * 应用拆分记录 服务类
 *
 *
 * @author yunke.cao

 * @createTime 2025/07/04 14:07:00
 */
@Service
public class ResAppSplitRecordLogService extends ServiceImpl<ResAppSplitRecordLogMapper, ResAppSplitRecordLog> {

  private static final String RES_APP_SPLIT_RECORD_LOG_CACHE_VALUE = "res_app_split_record_log_cache_value";

  /**
   * 获取应用拆分记录列表
   *
   * @param query 应用拆分记录查询条件
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.service.ResAppSplitRecordLogService>
   * @author yunke.cao
   * @date 2025/7/4 14:39
   */
  public Pages<ResAppSplitRecordLogVO> getResAppSplitRecordLogList(ResAppSplitRecordLogQuery query) {
    Page<ResAppSplitRecordLogVO> page = this.baseMapper.findResAppSplitRecordLog(query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

}
