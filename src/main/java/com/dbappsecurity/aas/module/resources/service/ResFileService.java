package com.dbappsecurity.aas.module.resources.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.datatag.entity.DataTag;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagMapper;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.entity.ResFileExcelVO;
import com.dbappsecurity.aas.module.resources.entity.ResFileQuery;
import com.dbappsecurity.aas.module.resources.entity.ResFileVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResFileMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 文件资源 服务类
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Slf4j
@Service
public class ResFileService extends ServiceImpl<ResFileMapper, ResFile> {

  private final AppConfig appConfig;

  private final DataTagMapper dataTagMapper;

  public ResFileService(AppConfig appConfig, DataTagMapper dataTagMapper) {
    this.appConfig = appConfig;
    this.dataTagMapper = dataTagMapper;
  }

  /**
   * 查询文件资源列表
   *
   * @param resFile 文件资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResFileVO>
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  public Pages<ResFileVO> getResFilePages(ResFileQuery resFile) {
    Page<ResFileVO> page = this.baseMapper.findResFilePage(resFile.getPages().toMpPage(), resFile);
    return Pages.fromMpPage(page);
  }

  /**
   * 查询文件资源列表(用于下拉框查询文件资源)
   *
   * @param resFile	文件资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResFileVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:38
  */
  public Pages<ResFileVO> getResFileSimplePages(ResFileQuery resFile){
    Page<ResFileVO> page = this.baseMapper.findResFileSimplePage(resFile.getPages().toMpPage(), resFile);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个文件资源
   *
   * @param resFileId 文件资源ID
   *
   * @return ResFileVO
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  public ResFileVO getResFile(Long resFileId) {
    ResFileVO resFileVO = new ResFileVO();
    ResFile resFile = this.getById(resFileId);
    if (ObjectUtil.isNotNull(resFile)) {
      BeanUtils.copyProperties(resFile, resFileVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return resFileVO;
  }

  /**
   * 导出文件资源文件 导出的字段为页面展示字段
   *
   * @param resFile 文件资源查询条件对象
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author stream.shen
   * @date 2022/11/23 20:48
   */
  public JSONObject exportResFile(ResFileQuery resFile) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResFileName();
      exportResultPath =
          appConfig.getExcelExportDir() + "文件清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出文件资源的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出文件资源的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      resFile.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<ResFileExcelVO> page = this.baseMapper.findResFileExcelExportPage(resFile.getPages().toMpPage(), resFile);
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //应用状态
      selectMap.put(6, Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .collect(Collectors.toList()));
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "文件清单")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap))
          .doFill(page.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出文件资源Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 根据文件资源的校验和与文件名获取已存在的文件资源
   *
   * @param fileChecksum 文件校验和
   * @param fileName     文件名
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResFile 已存在的文件资源，如果不存在则返回null
   *
   * @author spike.wang
   * @date 2022/6/30 19:27
   */
  public ResFile getByChecksumAndFileName(String fileChecksum, String fileName) {
    QueryWrapper<ResFile> resFileQueryWrapper = new QueryWrapper<>();
    resFileQueryWrapper.eq(ResFile.FILE_CHECKSUM, fileChecksum)
        .eq(ResFile.FILE_NAME, fileName);

    return this.getOne(resFileQueryWrapper, false);
  }

  /**
   * 统计文件类型TOP10
   *
   * @param resFile 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:37
   */
  public ArrayList<ReportChart> getResFileTypeTop10(ResFileQuery resFile) {
    return this.baseMapper.findResFileTypeTop10(resFile);
  }

  /**
   * 应用文件统计TOP10
   *
   * @param resFile 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:38
   */
  public ArrayList<ReportChart> getResFileAppTop10(ResFileQuery resFile) {
    return this.baseMapper.findResFileAppTop10(resFile);
  }

  /**
   * 统计文件敏感数据特征分布
   *
   * @param resFile 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:38
   */
  public LinkedList<ReportChart> getResFileSensitiveData(ResFileQuery resFile) {
    // 敏感数据特征标签
    String sensitiveDataTag = resFile.getSensitiveDataTag();
    if (StrUtil.isBlank(sensitiveDataTag)) {
      sensitiveDataTag = appConfig.getDefaultSensitiveDataTagName();
    }
    List<String> dataTagNameList = CollUtil.toList(sensitiveDataTag.split(StringPool.COMMA));
    LinkedList<ReportChart> reportCharts = new LinkedList<>();
    dataTagNameList.add(sensitiveDataTag);
    boolean isExists = false;
    for (String dataTagName : dataTagNameList) {
      resFile.setSensitiveDataTag(dataTagName);
      ReportChart reportChart = this.baseMapper.findResFileSensitiveData(resFile);
      if (!isExists && dataTagName.equals(sensitiveDataTag)) {
        reportChart.setName("交集");
        reportCharts.addFirst(reportChart);
        isExists = true;
      } else {
        DataTag dataTag = new LambdaQueryChainWrapper<>(this.dataTagMapper).eq(DataTag::getDataTagName, dataTagName).one();
        if (dataTag != null) {
          reportChart.setBusinessId(dataTag.getDataTagId());
        }
        reportCharts.add(reportChart);
      }
    }

    // 判断当前敏感数据统计值是否都为0，是 直接返回空数据 否 返回统计数组
    boolean hasNoZeroValue = reportCharts.stream().anyMatch(v -> v.getValue() > 0);
    return !hasNoZeroValue ? new LinkedList<>() : reportCharts;
  }

  /**
   * 获取文件资源文件类型下拉框集合
   *
   * @param resFile
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2023/2/17 17:43
   */
  public ArrayList<String> getResFileFileTypeSelect(ResFileQuery resFile){
    return this.baseMapper.getResFileFileTypeSelect(resFile);
  }

  /**
   * 获取文件资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
  public ArrayList<RelateAppGroupVO> resFileRelateAppGroup(ResFileQuery resFile){
    return this.baseMapper.resFileRelateAppGroup(resFile);
  }

}
