package com.dbappsecurity.aas.module.datatag.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusiness;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessBO;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessQuery;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagBusinessMapper;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.resources.service.SelectSheetWriteHandler;
import com.dbappsecurity.aas.utils.DecryptUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 业务数据标签表 服务类
 *
 * @author zhen.li
 * @ClassName DataTagBusinessService2.java
 * @createTime 2024/11/14 19:34:00
 */
@Slf4j
@Service
public class DataTagBusinessService extends ServiceImpl<DataTagBusinessMapper, DataTagBusiness> {

  private static final String CACHE_NAME = "data_tag_business";

  private final AppConfig appConfig;

  public DataTagBusinessService(AppConfig appConfig) {
    this.appConfig = appConfig;
  }

  /**
   * 查询业务数据标签列表
   *
   * @param query 业务数据标签查询对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/7/19 10:03
   */
  public Pages<DataTagBusinessVO> getDataTagBusinessList(DataTagBusinessQuery query) {
    Page<DataTagBusinessVO> page = this.baseMapper.findDataTagBusinessList(
        query.getPages().toMpPage(DataTagBusinessVO.class), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 新增业务数据标签
   *
   * @param dataTagBusiness 业务数据标签业务对象
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO
   *
   * @author zhen.li
   * @date 2024/7/19 10:30
   */
  @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
  public DataTagBusinessVO insertDataTagBusiness(DataTagBusinessBO dataTagBusiness) {
    // 获取业务数据标签名称
    String dataTagBusinessName = dataTagBusiness.getDataTagBusinessName();
    // 判断该名称是否已存在，若已存在则给出提示
    Long count = new QueryChainWrapper<>(this.baseMapper).eq(DataTagBusiness.DATA_TAG_BUSINESS_NAME,
            dataTagBusinessName)
        .count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前业务数据标签名称已存在,不可重复录入");
    }
    // 新增业务数据标签
    this.baseMapper.insert(dataTagBusiness);
    return wrapperDataTagBusinessVO(dataTagBusiness);
  }

  /**
   * 修改业务数据标签
   *
   * @param dataTagBusinessBO 业务数据标签业务对象
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO
   *
   * @author zhen.li
   * @date 2024/7/19 11:06
   */
  @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
  public DataTagBusinessVO updateDataTagBusiness(DataTagBusinessBO dataTagBusinessBO) {
    // 获取业务数据标签ID
    String dataTagBusinessId = dataTagBusinessBO.getDataTagBusinessId();
    // 判断当前业务数据标签是否存在
    DataTagBusiness dataTagBusiness = this.baseMapper.selectById(dataTagBusinessId);
    if (dataTagBusiness == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前业务数据标签ID不存在");
    }
    // 判断该名称是否已存在，若已存在则给出提示
    Long count = new QueryChainWrapper<>(this.baseMapper).eq(DataTagBusiness.DATA_TAG_BUSINESS_NAME,
            dataTagBusinessBO.getDataTagBusinessName())
        .ne(DataTagBusiness.DATA_TAG_BUSINESS_ID, dataTagBusinessId)
        .count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前业务数据标签名称已存在,不可重复录入");
    }
    BeanUtils.copyProperties(dataTagBusinessBO, dataTagBusiness);
    this.baseMapper.updateById(dataTagBusiness);
    return wrapperDataTagBusinessVO(dataTagBusiness);
  }

  /**
   * 修改业务数据标签状态
   *
   * @param dataTagBusinessBO 业务数据标签业务对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/7/19 11:14
   */
  @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
  public ArrayList<DataTagBusinessVO> updateDataTagBusinessStatus(DataTagBusinessBO dataTagBusinessBO) {
    // 获取业务数据标签ID
    String dataTagBusinessId = dataTagBusinessBO.getDataTagBusinessId();
    ArrayList<DataTagBusinessVO> dataTagBusinessVOList = new ArrayList<>();
    List<String> dataTagBusinessIdList = CharSequenceUtil.split(dataTagBusinessId, ",");
    List<DataTagBusiness> dataTagBusinesseList = this.baseMapper.selectByIds(dataTagBusinessIdList);
    long targetNameCount = dataTagBusinesseList.stream().map(DataTagBusiness::getDataTagBusinessName).filter("其他"::equals)
        .count();
    // 判断是否包含‘其他’的标签名称并且状态为禁用
    if (targetNameCount > 0 && EnableStatusEnum.DISABLE.getValue().equals(dataTagBusinessBO.getDataTagBusinessStatus())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前业务数据标签名称包含‘其他’，‘其他’不可以修改成禁用状态，请修改后重试");
    }
    for (DataTagBusiness dataTagBusiness : dataTagBusinesseList) {
      dataTagBusiness.setDataTagBusinessStatus(dataTagBusinessBO.getDataTagBusinessStatus());
      this.baseMapper.updateById(dataTagBusiness);
      dataTagBusinessVOList.add(wrapperDataTagBusinessVO(dataTagBusiness));
    }
    return dataTagBusinessVOList;
  }

  /**
   * 删除业务数据标签
   *
   * @param dataTagBusinessId 业务数据标签ID
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO
   *
   * @author zhen.li
   * @date 2024/7/19 11:07
   */
  @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
  public ArrayList<DataTagBusinessVO> deleteDataTagBusiness(String dataTagBusinessId) {
    List<String> dataTagBusinessIdList = CharSequenceUtil.split(dataTagBusinessId, ",");
    List<DataTagBusiness> dataTagBusinesseList = this.baseMapper.selectByIds(dataTagBusinessIdList);
    // 判断是否包含系统内置的业务数据标签
    long systemCount = dataTagBusinesseList.stream().map(DataTagBusiness::getDataTagBusinessSource).filter(
            SourceEnum.SYSTEM.getValue()::equals)
        .count();
    if (systemCount > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前业务数据标签名称包含系统内置，系统内置不可以删除，请修改后重试");
    }
    ArrayList<DataTagBusinessVO> dataTagBusinessList = new ArrayList<>();
    dataTagBusinesseList.forEach(v -> dataTagBusinessList.add(wrapperDataTagBusinessVO(v)));
    // 删除业务数据标签
    this.baseMapper.deleteByIds(dataTagBusinessIdList);
    return dataTagBusinessList;
  }

  /**
   * 为调用恒脑的API打标接口，获取业务敏感数据标签集合
   * <p>字段：tag: 业务敏感数据标签名称 desc: 业务敏感数据标签描述</p>
   *
   * @return java.util.List<java.util.Map<java.lang.String,java.lang.String>>
   *
   * @date 2024/7/23 19:35
  */
  @Cacheable(cacheNames = CACHE_NAME, key = "#root.method.name")
  public List<Map<String, String>> getDataTagBusinessListForHengnao() {
    List<Map<String, String>> tagMapList = new ArrayList<>();
    // 查询所有启用状态的业务敏感数据
    List<DataTagBusiness> dataTagBusinessList = new QueryChainWrapper<>(this.baseMapper)
        .eq(DataTagBusiness.DATA_TAG_BUSINESS_STATUS, EnableStatusEnum.ENABLE.getValue())
        .list();
    for (DataTagBusiness dataTagBusiness : dataTagBusinessList) {
      Map<String, String> tagMap = new HashMap<>();
      tagMap.put("tag", dataTagBusiness.getDataTagBusinessName());
      tagMap.put("desc", dataTagBusiness.getDataTagBusinessDesc());
      tagMapList.add(tagMap);
    }
    return tagMapList;
  }

  private DataTagBusinessVO wrapperDataTagBusinessVO(DataTagBusiness dataTagBusiness) {
    DataTagBusinessVO dataTagBusinessVO = new DataTagBusinessVO();
    BeanUtils.copyProperties(dataTagBusiness, dataTagBusinessVO);
    return dataTagBusinessVO;
  }

  /**
   * 导入业务数据标签升级规则
   *
   * @param fileUploadDTO	文件上传对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/11/14 19:46
  */
  @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
  public ArrayList<DataTagBusinessVO> importDataTagBusinessUpgradeRule(FileUploadDTO fileUploadDTO) {
    String dataTagNameUpgradePath = fileUploadDTO.getUploadFilePath();
    File policyFile = new File(dataTagNameUpgradePath);

    //校验并解密文件，解密之后，文件即为标准的zip文件
    DecryptUtil.decryptRulePackage(policyFile);

    File zipFile = null;
    InputStream ins = null;
    ZipFile zip = null;
    try {
      zipFile = new File(policyFile.getName());
      ins = Files.newInputStream(policyFile.toPath());
      inputStreamToFile(ins, zipFile);
      zip = new ZipFile(zipFile, StandardCharsets.UTF_8);
      for (Enumeration<? extends ZipEntry> enumeration = zip.entries(); enumeration.hasMoreElements();) {
        ZipEntry entry = enumeration.nextElement();
        if (entry.isDirectory()) {
          continue;
        }
        String entryName = entry.getName();
        if (StrUtil.isBlank(entryName)) {
          continue;
        }
        // entryName 格式: upgrade_rule/xxx.xlsx
        // 截取文件名称
        String fileName = entryName.substring(entryName.lastIndexOf(StringPool.SLASH) + 1);
        if (fileName.contains("..")) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "导入业务数据标签文件名异常!");
        }
        InputStream inputStream = zip.getInputStream(entry);
        File entryFile = new File(fileName);
        inputStreamToFile(inputStream, entryFile);
        // 判断文件是否为脆弱性策略json配置文件，如果是，解析json数据，并导入策略配置
        if (fileName.endsWith(".xlsx")) {
          try {
            List<DataTagBusiness> dataTagBusinessList = convertInputStreamToString(new File(fileName));
            // 根据策略配置覆盖或者新增策略
            coverOrInsertDataTagBusiness(dataTagBusinessList);
          } catch (Exception e) {
            log.error("业务数据标签导入入库异常：", e);
            throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) " 业务数据标签导入入库异常");
          } finally {
            FileUtil.del(entryFile);
          }
        }
      }
    } catch (Exception e) {
      log.error("业务数据标签导入失败", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) " 业务数据标签文件导入失败");
    } finally {
      try {
        if (zip != null) {
          zip.close();
        }
        if (ins != null) {
          ins.close();
        }
      } catch (IOException e) {
        log.error("业务数据标签文件资源关闭异常", e);
      }
      if (zipFile != null) {
        FileUtil.del(zipFile);
      }
    }
    return new ArrayList<>();
  }

  private List<DataTagBusiness> convertInputStreamToString(File file) {
    List<DataTagBusiness> dataTagBusinessList = new ArrayList<>();
    try(FileInputStream fis = new FileInputStream(file)) {
      Workbook workbook = new XSSFWorkbook(fis);
      // 获取第一个工作表
      Sheet sheet = workbook.getSheetAt(0);
      // 遍历工作表的每一行
      for (Row row : sheet) {
        // 跳过第一行标题行
        if (row.getRowNum() == 0) {
          continue;
        }
        // 将单元格的内容存入业务数据标签对象
        DataTagBusiness dataTagBusiness = new DataTagBusiness();
        dataTagBusiness.setDataTagBusinessName(row.getCell(0).getStringCellValue());
        dataTagBusiness.setDataTagBusinessStatus(row.getCell(1).getStringCellValue());
        dataTagBusiness.setDataTagBusinessDesc(row.getCell(2).getStringCellValue());
        dataTagBusiness.setDataTagBusinessSource(row.getCell(3).getStringCellValue());
        dataTagBusinessList.add(dataTagBusiness);
      }
    } catch (IOException e) {
      log.error("业务数据标签文件资源关闭异常", e);
    }
    return dataTagBusinessList;
  }

  /**
   * 覆盖或新增业务数据标签
   *
   * @param dataTagBusinessList 规则配置
   *
   * @author zhen.li
   * @date 2024/11/14 19:20
   */
  private void coverOrInsertDataTagBusiness(List<DataTagBusiness> dataTagBusinessList) {
    if (CollUtil.isNotEmpty(dataTagBusinessList)) {
      dataTagBusinessList.forEach(dataTagBusiness -> {
        String dataTagBusinessName = dataTagBusiness.getDataTagBusinessName();
        DataTagBusiness existedOne = new LambdaQueryChainWrapper<>(this.baseMapper).eq(DataTagBusiness::getDataTagBusinessName,
            dataTagBusinessName).one();
        String dataTagBusinessStatus = EnableStatusEnum.getValueByDesc(dataTagBusiness.getDataTagBusinessStatus()).getValue();
        String dataTagBusinessSource = dataTagBusiness.getDataTagBusinessSource().equals("系统内置") ? SourceEnum.SYSTEM.getValue() : SourceEnum.USER.getValue();
        // 如果存在，则更新，否则新增
        if (existedOne != null) {
          existedOne.setDataTagBusinessStatus(dataTagBusinessStatus);
          existedOne.setDataTagBusinessSource(dataTagBusinessSource);
          existedOne.setDataTagBusinessDesc(dataTagBusiness.getDataTagBusinessDesc());
          this.baseMapper.updateById(dataTagBusiness);
        } else {
          dataTagBusiness.setDataTagBusinessStatus(dataTagBusinessStatus);
          dataTagBusiness.setDataTagBusinessSource(dataTagBusinessSource);
          this.baseMapper.insert(dataTagBusiness);
        }
      });
    }
  }

  /**
   * 将文件存入本地
   *
   * @param ins	输入流
   * @param file 文件
   * @author zhen.li
   * @date 2023/6/25 14:49
   */
  private void inputStreamToFile(InputStream ins, File file) {
    try (OutputStream os = new FileOutputStream(file)) {
      int bytesRead;
      byte[] buffer = new byte[8192];
      while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
        os.write(buffer, 0, bytesRead);
      }
      os.flush();
    } catch (Exception e) {
      log.error("文件写入本地异常", e);
    }
  }

  /**
   *
   *
   * @param query	业务数据标签查询条件对象
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author zhen.li
   * @date 2024/11/14 20:25
  */
  public JSONObject exportDataTagBusiness(DataTagBusinessQuery query) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath = appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateDataTagBusinessName();
      exportResultPath = appConfig.getExcelExportDir() + "业务数据标签清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      // 输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出业务数据标签的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出业务数据标签的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      log.info(">>> 业务数据标签导出数据开始准备 <<<");
      query.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<DataTagBusinessVO> dataTagBusinessList = this.baseMapper.findDataTagBusinessList(query.getPages().toMpPage(),query);
      log.info(">>> 业务数据标签导出数据准备完成 <<<");
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      // 状态
      selectMap.put(1, Arrays.stream(EnableStatusEnum.values()).map(EnableStatusEnum::getDesc)
          .filter(CharSequenceUtil::isNotBlank)
          .collect(Collectors.toList()));
      // 来源
      selectMap.put(3, Arrays.asList("系统内置", "用户添加"));
      EasyExcel.write(exportResultPath)
          .withTemplate(exportTemplatePath)
          .sheet(0, "业务数据标签")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap))
          .doFill(dataTagBusinessList.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出业务数据标签Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

}
