package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 应用名称批量导入数据传输对象
 *
 * @author system
 */
@Data
public class AppNameImportItemDTO {

    /**
     * 原始应用名称
     */
    @ExcelProperty(value = "原始应用名称", index = 0)
    private String originalAppName;

    /**
     * 新应用名称
     */
    @ExcelProperty(value = "新应用名称", index = 1)
    private String newAppName;
}