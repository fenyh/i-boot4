package com.i.boot.excel;

import org.apache.poi.ss.usermodel.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Objects;

/**
 * Excel 导入助手（基于 Apache POI，非 fastexcel）
 * <p>
 * 校验规则：必填 / 最大长度 / 字典类型（先判空）；单行异常不阻断全批。
 * 错误回写：末列追加 {@code __error__}，失败 workbook 通过 {@link ExcelExportHelper#writeFailWorkbook} 流式生成。
 * </p>
 * <p>
 * 命名说明（I1）：简报中的 {@code import(InputStream, Class)} 为 Java 关键字不合法，
 * 已改为 {@link #importExcel}，并保留 {@link #doImport} 别名兼容；文档与调用请以 {@code importExcel} 为准。
 * </p>
 * <p>
 * 分批说明（I2）：导出侧已使用 {@code SXSSFWorkbook(window=500)} 支持 10w 分批刷盘；
 * 导入侧当前为 {@code WorkbookFactory.create} 一次性读取（内存受限），10w 量级流式待后续：
 * 后续可改为 POI 事件模型（XSSF SAX / {@code StreamingReader}）或 fastexcel 流式按批次回调，
 * 以降低大文件内存占用。测试以 2000 行模拟验证 SXSSF 窗口与导入回读一致性，10w 理论同窗口机制。
 * </p>
 */
public class ExcelImportHelper {

    private ExcelImportHelper() {
    }

    /**
     * 导入（简报 {@code import} 为 Java 关键字不合法，实际方法名为 {@code importExcel}；保留 {@code doImport} 别名兼容）
     */
    public static <T> ImportResult<T> importExcel(InputStream in, Class<T> clazz) throws IOException {
        return doImport(in, clazz);
    }

    /**
     * 兼容别名（与 {@link #importExcel} 等价）
     */
    public static <T> ImportResult<T> doImport(InputStream in, Class<T> clazz) throws IOException {
        Objects.requireNonNull(in, "InputStream 不能为空");
        Objects.requireNonNull(clazz, "clazz 不能为空");
        List<Field> fields = ExcelExportHelper.getExcelFields(clazz);
        List<String> headers = new ArrayList<>();
        Map<Field, Integer> fieldToCol = new HashMap<>();
        for (Field f : fields) {
            ExcelField ann = f.getAnnotation(ExcelField.class);
            String h = ann != null ? ann.header() : f.getName();
            headers.add(h);
        }

        List<T> success = new ArrayList<>();
        List<FailRow> fails = new ArrayList<>();
        List<List<String>> failRowsForWorkbook = new ArrayList<>();

        Workbook wb;
        try {
            wb = WorkbookFactory.create(in);
        } catch (Exception e) {
            throw new IOException("读取 Excel 失败", e);
        }

        try (Workbook workbook = wb) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                ImportResult<T> r = new ImportResult<>();
                r.setSuccessRows(success);
                r.setFailRows(fails);
                r.setFailWorkbookBytes(null);
                return r;
            }
            // 表头行
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> headerIndexMap = new HashMap<>();
            if (headerRow != null) {
                for (Cell c : headerRow) {
                    String v = getCellString(c);
                    if (v != null) {
                        v = v.trim();
                    }
                    if (v != null && !v.isEmpty()) {
                        headerIndexMap.put(v, c.getColumnIndex());
                    }
                }
            }
            // 建立字段到列索引映射（避免 indexOf O(n²)）
            for (int i = 0; i < fields.size(); i++) {
                Field f = fields.get(i);
                ExcelField ann = f.getAnnotation(ExcelField.class);
                String h = ann != null ? ann.header() : f.getName();
                Integer idx = headerIndexMap.get(h);
                if (idx != null) {
                    fieldToCol.put(f, idx);
                } else {
                    // 按声明顺序兜底（若表头缺失但列顺序一致）
                    fieldToCol.put(f, i);
                }
            }

            DataFormatter formatter = new DataFormatter();
            int lastRow = sheet.getLastRowNum();
            for (int rIdx = 1; rIdx <= lastRow; rIdx++) {
                Row row = sheet.getRow(rIdx);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }
                int excelRowNum = rIdx + 1; // Excel 实际行号
                T instance;
                try {
                    instance = clazz.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    // 无法实例化则记录失败
                    List<String> raw = collectRowStrings(row, headers.size(), formatter);
                    String err = "实例化失败: " + e.getMessage();
                    fails.add(new FailRow(excelRowNum, null, err));
                    List<String> withErr = new ArrayList<>(raw);
                    // 补齐列数
                    while (withErr.size() < headers.size()) {
                        withErr.add("");
                    }
                    withErr.add(err);
                    failRowsForWorkbook.add(withErr);
                    continue;
                }

                List<String> rawStrings = collectRowStrings(row, headers.size(), formatter);
                // 保证 rawStrings 长度与 headers 对齐，填充空
                while (rawStrings.size() < headers.size()) {
                    rawStrings.add("");
                }

                List<String> errors = new ArrayList<>();
                // 逐字段设值与校验
                for (Field f : fields) {
                    ExcelField ann = f.getAnnotation(ExcelField.class);
                    Integer colIdx = fieldToCol.get(f);
                    String cellStr = "";
                    if (colIdx != null && colIdx < rawStrings.size()) {
                        cellStr = rawStrings.get(colIdx);
                    } else if (colIdx != null) {
                        Cell c = row.getCell(colIdx);
                        cellStr = c == null ? "" : formatter.formatCellValue(c);
                    }
                    if (cellStr == null) {
                        cellStr = "";
                    }
                    String trimmed = cellStr.trim();

                    // 必填校验
                    if (ann != null && ann.required()) {
                        if (trimmed.isEmpty()) {
                            errors.add(ann.header() + "必填不能为空");
                            continue;
                        }
                    }
                    // 字典校验（先判空）
                    if (ann != null && !ann.dictType().isEmpty()) {
                        if (trimmed.isEmpty()) {
                            errors.add(ann.header() + "字典[" + ann.dictType() + "]不能为空");
                            continue;
                        }
                        // 首版仅判空，不校验具体字典值
                    }
                    // 最大长度
                    if (ann != null && ann.maxLength() > 0) {
                        if (trimmed.length() > ann.maxLength()) {
                            errors.add(ann.header() + "长度不能超过" + ann.maxLength());
                            continue;
                        }
                    }
                    // 空值且非必填，跳过设值
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    // 类型转换
                    f.setAccessible(true);
                    try {
                        Object converted = convert(trimmed, f.getType(), ann);
                        f.set(instance, converted);
                    } catch (Exception e) {
                        errors.add(ann != null ? ann.header() + "格式错误: " + e.getMessage() : f.getName() + "格式错误");
                    }
                }

                if (errors.isEmpty()) {
                    success.add(instance);
                } else {
                    String errMsg = String.join("; ", errors);
                    fails.add(new FailRow(excelRowNum, instance, errMsg));
                    List<String> withErr = new ArrayList<>(rawStrings);
                    while (withErr.size() < headers.size()) {
                        withErr.add("");
                    }
                    withErr.add(errMsg);
                    failRowsForWorkbook.add(withErr);
                }
            }
        }

        byte[] failBytes = null;
        if (!fails.isEmpty()) {
            failBytes = ExcelExportHelper.writeFailWorkbook(headers, failRowsForWorkbook);
        }

        ImportResult<T> result = new ImportResult<>();
        result.setSuccessRows(success);
        result.setFailRows(fails);
        result.setFailWorkbookBytes(failBytes);
        return result;
    }

    private static boolean isRowEmpty(Row row) {
        if (row == null) return true;
        // 仅当物理单元格数为 0 时视为空行；含空字符串单元格的行仍需校验（必填等）
        if (row.getPhysicalNumberOfCells() == 0) {
            return true;
        }
        // 若所有已创建单元格均为 BLANK 且无字符串空值，则跳过尾部空白行
        boolean hasContentCell = false;
        for (Cell c : row) {
            if (c == null) continue;
            if (c.getCellType() != CellType.BLANK) {
                hasContentCell = true;
                break;
            }
        }
        return !hasContentCell;
    }

    private static List<String> collectRowStrings(Row row, int headerSize, DataFormatter formatter) {
        List<String> list = new ArrayList<>();
        int lastCell = Math.max(row.getLastCellNum(), headerSize);
        if (lastCell < 0) lastCell = headerSize;
        for (int i = 0; i < lastCell; i++) {
            Cell c = row.getCell(i);
            if (c == null) {
                list.add("");
            } else {
                list.add(formatter.formatCellValue(c).trim());
            }
            if (list.size() >= headerSize && i >= headerSize) {
                // 超出表头列的额外数据，仍收集但截断到表头+1 列以内由上层处理
                if (list.size() > headerSize + 1) break;
            }
        }
        // 截断到 headerSize（避免返回 subList 视图）
        if (list.size() > headerSize) {
            return new ArrayList<>(list.subList(0, headerSize));
        }
        return list;
    }

    private static final DataFormatter SHARED_FORMATTER = new DataFormatter();

    private static String getCellString(Cell cell, DataFormatter formatter) {
        if (cell == null) return "";
        DataFormatter f = formatter != null ? formatter : SHARED_FORMATTER;
        return f.formatCellValue(cell);
    }

    private static String getCellString(Cell cell) {
        return getCellString(cell, null);
    }

    private static Object convert(String s, Class<?> target, ExcelField ann) throws Exception {
        if (target == String.class) {
            return s;
        } else if (target == Integer.class || target == int.class) {
            return Integer.parseInt(s);
        } else if (target == Long.class || target == long.class) {
            return Long.parseLong(s);
        } else if (target == Double.class || target == double.class) {
            return Double.parseDouble(s);
        } else if (target == Float.class || target == float.class) {
            return Float.parseFloat(s);
        } else if (target == BigDecimal.class) {
            return new BigDecimal(s);
        } else if (target == Boolean.class || target == boolean.class) {
            String low = s.toLowerCase();
            if ("true".equals(low) || "1".equals(low) || "是".equals(low) || "yes".equals(low)) return true;
            if ("false".equals(low) || "0".equals(low) || "否".equals(low) || "no".equals(low)) return false;
            return Boolean.parseBoolean(low);
        } else if (target == LocalDate.class) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd";
            return LocalDate.parse(s, DateTimeFormatter.ofPattern(fmt));
        } else if (target == LocalDateTime.class) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd HH:mm:ss";
            if ("yyyy-MM-dd".equals(fmt)) fmt = "yyyy-MM-dd HH:mm:ss";
            // 兼容两种格式
            try {
                return LocalDateTime.parse(s, DateTimeFormatter.ofPattern(fmt));
            } catch (Exception e) {
                // 尝试 ISO
                return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
        } else if (target == Date.class) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd";
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(fmt);
            return sdf.parse(s);
        }
        // 兜底
        return s;
    }
}
