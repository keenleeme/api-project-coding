package com.dbappsecurity.aas.module.resources.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件日志操作类型
 *
 * @author zhen.li
 * @ClassName ResOpTypeEnum.java
 * @createTime 2022/8/20 15:33:00
 */
@Getter
@AllArgsConstructor
public enum ResOpTypeEnum {

    /**
     * 下载
     */
    DOWNLOAD("download"),
    /**
     * 上传
     */
    UPLOAD("upload");

    @EnumValue
    @JsonValue
    private final String value;

    @Override
    public String toString() {
        return this.value;
    }
}
