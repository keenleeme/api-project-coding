package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import java.util.List;
import java.util.Map;
import org.apache.poi.hssf.usermodel.HSSFDataValidation;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddressList;

/**
 * 导出下拉框处理类
 *
 * @author stream.shen
 * @ClassName ResAppSelectSheetWriteHandler.java
 * @createTime 2022/11/23 15:55:00
 */
public class SelectSheetWriteHandler implements SheetWriteHandler {

  /**
   * 下拉数据保存map
   * <br>
   * key对应需要实现下拉框列的下标，自左到右从0递增； value对应数据下拉集合。
   * 注意:集合中的数据需要去重
   */
  private final Map<Integer, List<String>> selectMap;

  public SelectSheetWriteHandler(Map<Integer, List<String>> selectMap) {
    this.selectMap = selectMap;
  }

  @Override
  public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
    if (MapUtil.isEmpty(this.selectMap)) {
      return;
    }
    //获取需要设置下拉框的sheet页
    Sheet curSheet = writeSheetHolder.getSheet();
    DataValidationHelper validationHelper = curSheet.getDataValidationHelper();
    Workbook currWorkbook = writeWorkbookHolder.getWorkbook();
    //写入数据字典
    for (Map.Entry<Integer, List<String>> entry : selectMap.entrySet()) {
      //创建数据字典的sheet页
      String dictSheetName =  "dictSheet" + entry.getKey();
      Sheet dictSheet = currWorkbook.createSheet(dictSheetName);
      //隐藏数据字典的sheet页
      currWorkbook.setSheetHidden(currWorkbook.getSheetIndex(dictSheetName), true);
      // 设置下拉单元格的首行、末行、首列、末列
      CellRangeAddressList rangeAddressList = new CellRangeAddressList(1, 65533, entry.getKey(), entry.getKey());
      if(CollectionUtil.isEmpty(entry.getValue())){
        continue;
      }
      int rowLen = entry.getValue().size();
      // 设置字典sheet页的值 每一列一个字典项
      for (int i = 0; i < rowLen; ++i) {
        Row row = dictSheet.getRow(i);
        if (row == null) {
          row = dictSheet.createRow(i);
        }
        row.createCell(entry.getKey()).setCellValue(entry.getValue().get(i));
      }
      String excelColumn = convertNum2Alphabet(entry.getKey());
      //下拉框数据来源 eg:字典sheet!$B1:$B2
      String refers = dictSheetName + "!$" + excelColumn + "$1:$" + excelColumn + "$" + rowLen;
      //创建可被其它单元格引用的名称
      Name name = currWorkbook.createName();
      // 设置名称的名字
      String nameName = "dict" + entry.getKey();
      name.setNameName(nameName);
      // 设置公式
      name.setRefersToFormula(refers);
      // 设置引用约束
      DataValidationConstraint constraint = validationHelper.createFormulaListConstraint(nameName);
      // 设置约束
      DataValidation validation = validationHelper.createValidation(constraint, rangeAddressList);
      if (validation instanceof HSSFDataValidation) {
        validation.setSuppressDropDownArrow(false);
      } else {
        validation.setSuppressDropDownArrow(true);
        validation.setShowErrorBox(true);
      }
      // 阻止输入非下拉框的值
      validation.setErrorStyle(DataValidation.ErrorStyle.STOP);
      validation.createErrorBox("提示", "此值与单元格定义格式不一致！");
      // 添加下拉框约束
      writeSheetHolder.getSheet().addValidationData(validation);
    }
  }

  private static final char[] ALPHABET = new char[]{'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L',
      'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'};

  private static String convertNum2Alphabet(int num) {
    String column;
    int len = ALPHABET.length - 1;
    int first = num / len;
    int second = num % len;
    if (num <= len) {
      column = ALPHABET[num] + "";
    } else {
      column = ALPHABET[first - 1] + "";
      if (second == 0) {
        column = column + ALPHABET[len] + "";
      } else {
        column = column + ALPHABET[second - 1] + "";
      }
    }
    return column;
  }

}
