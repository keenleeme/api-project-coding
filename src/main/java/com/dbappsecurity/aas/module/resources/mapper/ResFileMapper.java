package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.entity.ResFileExcelVO;
import com.dbappsecurity.aas.module.resources.entity.ResFileQuery;
import com.dbappsecurity.aas.module.resources.entity.ResFileVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;

/**
 * 文件资源 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Mapper
public interface ResFileMapper extends BaseMapper<ResFile> {

  /**
   * 文件资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  Page<ResFileVO> findResFilePage(@Param("page") Page page, @Param("query") ResFileQuery query);

  /**
   * 文件资源 excel导出分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResFileExcelVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/31 10:49
  */
  Page<ResFileExcelVO> findResFileExcelExportPage(@Param("page") Page page, @Param("query") ResFileQuery query);

  /**
   * 文件资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *              
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResFileVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:39
  */
  Page<ResFileVO> findResFileSimplePage(@Param("page") Page page, @Param("query") ResFileQuery query);

  /**
   * 更新文件资源信息
   *
   * @param resFile	文件资源对象
   * @return int
   * @author zhen.li
   * @date 2022/8/31 15:01
  */
  int updateResFile(ResFile resFile);

  /**
   * 统计文件类型TOP10
   *
   * @param query 查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @author zhen.li
   * @date 2022/11/23 16:37
  */
  ArrayList<ReportChart> findResFileTypeTop10(@Param("query") ResFileQuery query);

  /**
   * 应用文件统计TOP10
   *
   * @param query 查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @author zhen.li
   * @date 2022/11/23 16:38
   */
  ArrayList<ReportChart> findResFileAppTop10(@Param("query") ResFileQuery query);

  /**
   * 统计文件敏感数据特征分布
   *
   * @param query 查询条件对象
   * @return com.dbappsecurity.aas.module.resources.entity.chart.ReportChart
   * @author zhen.li
   * @date 2022/11/23 16:38
   */
  ReportChart findResFileSensitiveData(@Param("query") ResFileQuery query);

  /**
   * 文件资源文件类型下拉数据查询
   *
   * @param query	 查询条件对象
   * @return java.util.ArrayList<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/2/20 9:56
  */
  ArrayList<String> getResFileFileTypeSelect(@Param("query") ResFileQuery query);


  /**
   * 获取文件资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
   ArrayList<RelateAppGroupVO> resFileRelateAppGroup(@Param("query")  ResFileQuery resFile);

}
