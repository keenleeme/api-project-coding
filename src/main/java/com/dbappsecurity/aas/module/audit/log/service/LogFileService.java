package com.dbappsecurity.aas.module.audit.log.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.audit.log.entity.FileLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogFileVO;
import com.dbappsecurity.aas.module.audit.log.mapper.LogFileMapper;
import org.springframework.stereotype.Service;


/**
 * 服务类
 *
 * @author stream.shen
 * @createTime 2022/07/08 11:06:00
 */
@Service
public class LogFileService extends ServiceImpl<LogFileMapper, FileLog> {


  /**
   * 文件日志查询列表
   *
   * @param logFile 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.audit.log.entity.LogFileVO>
   *
   * @author stream.shen
   * @date 2022/07/08 11:06:00
   */
  public Pages<LogFileVO> getLogFilePages(LogFileQuery logFile) {
    Page<LogFileVO> page = this.baseMapper.findLogFilePage(logFile.getPages().toMpPage(), logFile);
    return Pages.fromMpPage(page);
  }

}
