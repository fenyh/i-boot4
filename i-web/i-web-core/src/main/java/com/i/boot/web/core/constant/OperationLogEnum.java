package com.i.boot.web.core.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : hui
 * @date : Created in 2022/7/4 23:23
 * @description : 操作日志枚举
 */
@Getter
@AllArgsConstructor
public enum OperationLogEnum {
    /**
     * 操作标识，添加
     */
    ADD("添加"),
    UPDATE("修改"),
    DEL("删除"),
    QUERY("查询"),
    QUERY_LIST("列表查询"),
    QUERY_PAGE("分页查询"),
    IMPORT("导入"),
    EXPORT("导出"),
    FILE_IMPORT("文件上传"),
    FILE_MERGE("文件合并"),
    CUSTOM("其他");
    private final String value;
}
