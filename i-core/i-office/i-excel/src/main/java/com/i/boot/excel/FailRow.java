package com.i.boot.excel;

/**
 * 导入失败行
 *
 * @param rowNum 行号（从 1 开始，含表头为 1，数据从 2 开始，或按 Excel 实际行号）
 * @param row    原始行对象（已部分赋值）
 * @param error  错误信息
 */
public record FailRow(int rowNum, Object row, String error) {
}
