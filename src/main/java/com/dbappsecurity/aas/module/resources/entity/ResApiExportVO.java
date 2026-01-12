package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiTypeEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API资源导出对象
 *
 * @author stream.shen
 * @ClassName ResApiExportVO.java
 * @createTime 2022/8/22 17:10:00
 */
@Data
@Accessors(chain = true)
public class ResApiExportVO {

  /**
   * API名称
   */
  @ExcelProperty(value = "API名称")
  private String apiName;

  /**
   * API类型
   */
  @ExcelProperty(value = "API类型", converter = ApiTypeEnumConverter.class)
  private ApiTypeEnum apiType;

  /**
   * API请求方式
   */
  @ExcelProperty(value = "API请求方式")
  private String apiMethod;

  /**
   * API接口方法-API接口路径
   */
  @ExcelProperty(value = "API路径")
  private String apiPath;

  /**
   * 应用名称
   */
  @ExcelProperty(value = "关联应用")
  private String appName;

  /**
   * 应用包含的数据标签列表，多个标签用逗号隔开
   */
  @ExcelProperty(value = "数据标签")
  private String dataTagName;

  /**
   * 发现时间
   */
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
  private LocalDateTime lastActiveTime;

  public static class ResAppStatusEnumConverter implements Converter<ResStatusEnum> {

    @Override
    public WriteCellData<?> convertToExcelData(ResStatusEnum value, ExcelContentProperty contentProperty,
        GlobalConfiguration globalConfiguration) throws Exception {
      WriteCellData<String> writeCellData = new WriteCellData<>();
      writeCellData.setStringValue(value.getDesc());
      writeCellData.setType(CellDataTypeEnum.STRING);
      return writeCellData;
    }

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<ResStatusEnum> context) throws Exception {
      WriteCellData<String> writeCellData = new WriteCellData<>();
      writeCellData.setStringValue(context.getValue().getDesc());
      writeCellData.setType(CellDataTypeEnum.STRING);
      return writeCellData;
    }
  }

  public static class ApiTypeEnumConverter implements Converter<ApiTypeEnum> {

    @Override
    public WriteCellData<?> convertToExcelData(ApiTypeEnum value, ExcelContentProperty contentProperty,
        GlobalConfiguration globalConfiguration) throws Exception {
      WriteCellData<String> writeCellData = new WriteCellData<>();
      writeCellData.setStringValue(value.getDesc());
      writeCellData.setType(CellDataTypeEnum.STRING);
      return writeCellData;
    }

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<ApiTypeEnum> context) throws Exception {
      WriteCellData<String> writeCellData = new WriteCellData<>();
      writeCellData.setStringValue(context.getValue().getDesc());
      writeCellData.setType(CellDataTypeEnum.STRING);
      return writeCellData;
    }
  }

}

