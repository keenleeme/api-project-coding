package com.dbappsecurity.aas.module.distributed.config.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 表数据导入导出Mapper
 *
 * @author spike.wang
 * @ClassName DataImpExpMapper.java
 * @createTime 2023/9/1 11:06:00
 */
@Mapper
public interface DataImpExpMapper {

  /**
   * mapper语句ID：deleteOldData 方法
   *
   * @see #deleteOldData
   */
  String STATEMENT_ID_DELETE_OLD_DATA = DataImpExpMapper.class.getName() + ".deleteOldData";

  /**
   * mapper语句ID：importTable 方法
   *
   * @see #importTable
   */
  String STATEMENT_ID_IMPORT_TABLE = DataImpExpMapper.class.getName() + ".importTable";


  /**
   * 获取表的列名列表
   *
   * @param tableName 表名
   *
   * @return java.util.List<java.lang.String> 列名列表
   *
   * @author spike.wang
   * @date 2023/9/1 17:28
   */
  List<String> listTableColumns(@Param("tableName") String tableName);


  /**
   * 导出表数据
   *
   * @param tableName      表名
   * @param columnNameList 表中的字段名列表
   * @param where          导出的where条件
   * @param filePath       导出文件绝对路径
   *
   * @author spike.wang
   * @date 2023/9/1 11:09
   */
  void exportTable(
      @Param("tableName") String tableName,
      @Param("columnNameList") List<String> columnNameList,
      @Param("where") String where,
      @Param("filePath") String filePath
  );

  /**
   * 删除表中的旧数据。用于生成配置同步数据导入SQL，不会直接执行
   *
   * @param tableName      表名
   * @param columnNameList 表中的字段名列表
   * @param where          导出的where条件
   *
   * @author spike.wang
   * @date 2023/9/4 15:07
   */
  void deleteOldData(
      @Param("tableName") String tableName,
      @Param("columnNameList") List<String> columnNameList,
      @Param("where") String where
  );

  /**
   * 导入表数据。用于生成配置同步数据导入SQL，不会直接执行
   *
   * @param tableName      表名
   * @param columnNameList 表中的字段名列表
   * @param where          导出的where条件
   * @param filePath       导出文件绝对路径
   *
   * @author spike.wang
   * @date 2023/9/1 11:09
   */
  void importTable(
      @Param("tableName") String tableName,
      @Param("columnNameList") List<String> columnNameList,
      @Param("where") String where,
      @Param("filePath") String filePath
  );

}
