package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiRelatedInfoQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiVO;
import com.dbappsecurity.aas.module.report.query.mapper.ResAccountAccessApiReportQueryMapper;
import com.dbappsecurity.aas.module.resources.entity.json.AccountIdsConverter;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;

/**
 * 账号访问API次数分析报表
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiReportQueryService.java
 * @createTime 2023/9/21 10:12:00
 */
@Slf4j
@Service
public class ResAccountAccessApiReportQueryService {

  private final ResAccountAccessApiReportQueryMapper resAccountAccessApiReportQueryMapper;
  private final ResApiMapper resApiMapper;
  private final AppConfig appConfig;

  public ResAccountAccessApiReportQueryService(
      ResAccountAccessApiReportQueryMapper resAccountAccessApiReportQueryMapper,
      ResApiMapper resApiMapper, AppConfig appConfig) {
    this.resAccountAccessApiReportQueryMapper = resAccountAccessApiReportQueryMapper;
    this.resApiMapper = resApiMapper;
    this.appConfig = appConfig;
  }

  public Pages<ResAccountAccessApiVO> getResAccountAccessApiTimesList(ResAccountAccessApiQuery query) {
    if (StrUtil.isNotBlank(query.getAccountId())) {
      query.setAccountList(AccountIdsConverter.getInstance().convert(query.getAccountId()));
    }
    Page<ResAccountAccessApiVO> page = resAccountAccessApiReportQueryMapper.findResAccountAccessApiNum(
        query.getPages().toMpPage(ResAccountAccessApiVO.class), query);
    return Pages.fromMpPage(page);
  }

  public ArrayList<ResAccountAccessApiVO> getResAccountAccessApiRelatedInfo(ResAccountAccessApiRelatedInfoQuery query) {
    return resApiMapper.findResAccountAccessApiRelatedInfoList(query.getApiId());
  }

  public JSONObject exportResAccountAccessApiTimesList(ResAccountAccessApiQuery query) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResAccountAccessApiTimesName();
      exportResultPath =
          appConfig.getExcelExportDir() + "账号调用接口次数分析报表" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS")
              + ".xlsx";
      // 输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出账号调用接口次数的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出账号调用接口次数的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      query.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Pages<ResAccountAccessApiVO> accessApiTimesList = this.getResAccountAccessApiTimesList(query);
      // 处理关联信息填充
      this.fillRelatedInfoForExport(accessApiTimesList.getData());
      EasyExcel.write(exportResultPath)
          .withTemplate(exportTemplatePath)
          .sheet(0, "账号调用接口次数分析报表")
          .doFill(accessApiTimesList.getData());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出账号调用接口次数Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  private void fillRelatedInfoForExport(List<ResAccountAccessApiVO> resAccountAccessApiList) {
    ThreadPoolExecutor poolExecutor = new ThreadPoolExecutor(20, 20, 0, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(), new CustomizableThreadFactory("export-accountAccessApi-thread-pool-"));
    CountDownLatch countDownLatch = new CountDownLatch(resAccountAccessApiList.size());
    try {
      for (ResAccountAccessApiVO accountAccessApiVO : resAccountAccessApiList) {
        poolExecutor.submit(() -> {
          ArrayList<ResAccountAccessApiVO> infoList = resApiMapper.findResAccountAccessApiRelatedInfoList(
              accountAccessApiVO.getApiId());
          if (CollUtil.isNotEmpty(infoList)) {
            ResAccountAccessApiVO vo = infoList.get(0);
            accountAccessApiVO.setApiName(vo.getApiName());
            accountAccessApiVO.setAppName(vo.getAppName());
            accountAccessApiVO.setAppDomain(vo.getAppDomain());
          }

          countDownLatch.countDown();
        });
      }

      countDownLatch.await();
    } catch (Exception e) {
      log.error("等待填充账号调用接口次数分析报表字段超时，异常信息：{}", e);
    } finally {
      poolExecutor.shutdown();
    }
  }

}
