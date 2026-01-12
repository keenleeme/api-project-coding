package com.dbappsecurity.aas.module.resources.entity;

import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 批量导入应用名称结果业务类
 *
 * @author zhen.li
 * @ClassName AppNameImportResultBO.java
 * @createTime 2025/8/26 11:07:00
 */
@Data
@Accessors(chain = true)
public class AppNameImportResultBO {

    /**
     * 总导入条数
     */
    private Integer totalCount;

    /**
     * 成功条数
     */
    private Integer successCount;

    /**
     * 失败条数
     */
    private Integer failureCount;

    /**
     * 导入结果详情
     */
    private List<AppNameImportResultDetailBO> importResultDetails;

    /**
     * 结果描述
     */
    public String getResultDescription() {
        return String.format("一共导入%d条数据，其中成功%d条，失败%d条。", 
                totalCount, successCount, failureCount);
    }

    public static AppNameImportResultBO init() {
      return new AppNameImportResultBO().setTotalCount(0)
            .setSuccessCount(0)
            .setFailureCount(0);
    }
}