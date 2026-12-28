package com.i.boot.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Excel 导出助手（基于 Apache POI {@code SXSSFWorkbook} 流式写出，非 fastexcel）
 * <p>
 * 10w 分批：窗口 500，流式刷盘，支持 10w+ 大数据量导出；测试以 2000 行模拟验证，10w 理论同窗口机制（I2）。
 * 导入侧 10w 流式待后续（见 {@link ExcelImportHelper}）。
 * </p>
 */
public class ExcelExportHelper {

    private static final int SXSSF_WINDOW_SIZE = 500;

    private ExcelExportHelper() {
    }

    /**
     * 导出（需显式指定类型）
     */
    public static <T> void export(List<T> data, OutputStream out, Class<T> clazz) throws IOException {
        export(data, out, clazz, "Sheet1");
    }

    public static <T> void export(List<T> data, OutputStream out, Class<T> clazz, String sheetName) throws IOException {
        List<Field> fields = getExcelFields(clazz);
        List<String> headers = new ArrayList<>();
        for (Field f : fields) {
            headers.add(f.getAnnotation(ExcelField.class).header());
        }
        // 使用 SXSSFWorkbook 流式写出，支持 10w+ 分批
        try (SXSSFWorkbook wb = new SXSSFWorkbook(SXSSF_WINDOW_SIZE)) {
            Sheet sheet = wb.createSheet(sheetName == null ? "Sheet1" : sheetName);
            // 表头
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(wb);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            // 数据行
            if (data != null) {
                int rowIdx = 1;
                for (T item : data) {
                    Row row = sheet.createRow(rowIdx++);
                    for (int col = 0; col < fields.size(); col++) {
                        Field field = fields.get(col);
                        field.setAccessible(true);
                        Object val = null;
                        try {
                            val = field.get(item);
                        } catch (IllegalAccessException e) {
                            // 忽略
                        }
                        Cell cell = row.createCell(col);
                        setCellValue(cell, val, field.getAnnotation(ExcelField.class));
                    }
                    // 分批：SXSSF 已窗口化刷盘，无需手动 flush
                }
            }
            wb.write(out);
            out.flush();
        }
    }

    /**
     * 导出（自动推断类型，无数据时仅写表头失败则抛异常）
     */
    public static <T> void export(List<T> data, OutputStream out) throws IOException {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("数据为空时需指定 Class: 使用 export(data, out, Class)");
        }
        @SuppressWarnings("unchecked")
        Class<T> clazz = (Class<T>) data.get(0).getClass();
        export(data, out, clazz);
    }

    static List<Field> getExcelFields(Class<?> clazz) {
        List<Field> list = new ArrayList<>();
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(ExcelField.class)) {
                list.add(f);
            }
        }
        // 若无注解字段，兜底取所有字段
        if (list.isEmpty()) {
            for (Field f : clazz.getDeclaredFields()) {
                int mod = f.getModifiers();
                // 跳过静态与瞬态字段（如 serialVersionUID）
                if (java.lang.reflect.Modifier.isStatic(mod) || java.lang.reflect.Modifier.isTransient(mod)) {
                    continue;
                }
                list.add(f);
            }
        }
        return list;
    }

    private static CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static void setCellValue(Cell cell, Object val, ExcelField ann) {
        if (val == null) {
            cell.setCellValue("");
            return;
        }
        if (val instanceof String s) {
            cell.setCellValue(s);
        } else if (val instanceof Integer || val instanceof Long || val instanceof Short || val instanceof Byte) {
            cell.setCellValue(((Number) val).doubleValue());
        } else if (val instanceof Double d) {
            cell.setCellValue(d);
        } else if (val instanceof Float f) {
            cell.setCellValue(f.doubleValue());
        } else if (val instanceof BigDecimal bd) {
            cell.setCellValue(bd.doubleValue());
        } else if (val instanceof Boolean b) {
            cell.setCellValue(b);
        } else if (val instanceof LocalDate ld) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd";
            try {
                cell.setCellValue(ld.format(DateTimeFormatter.ofPattern(fmt)));
            } catch (Exception e) {
                cell.setCellValue(ld.toString());
            }
        } else if (val instanceof LocalDateTime ldt) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd HH:mm:ss";
            // 若注解仍为默认 yyyy-MM-dd，则对 LocalDateTime 使用带时分秒
            if ("yyyy-MM-dd".equals(fmt)) {
                fmt = "yyyy-MM-dd HH:mm:ss";
            }
            try {
                cell.setCellValue(ldt.format(DateTimeFormatter.ofPattern(fmt)));
            } catch (Exception e) {
                cell.setCellValue(ldt.toString());
            }
        } else if (val instanceof Date d) {
            String fmt = ann != null ? ann.dateFormat() : "yyyy-MM-dd";
            try {
                java.time.Instant instant = d.toInstant();
                java.time.ZoneId zone = java.time.ZoneId.systemDefault();
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern(fmt).withZone(zone);
                cell.setCellValue(dtf.format(instant));
            } catch (Exception e) {
                cell.setCellValue(d.toString());
            }
        } else {
            cell.setCellValue(val.toString());
        }
    }

    /**
     * 写入失败 workbook（末列追加 __error__）
     */
    static byte[] writeFailWorkbook(List<String> headers, List<List<String>> failRowsWithError) throws IOException {
        try (SXSSFWorkbook wb = new SXSSFWorkbook(SXSSF_WINDOW_SIZE)) {
            Sheet sheet = wb.createSheet("Sheet1");
            List<String> headWithError = new ArrayList<>(headers);
            headWithError.add("__error__");
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = createHeaderStyle(wb);
            for (int i = 0; i < headWithError.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headWithError.get(i));
                cell.setCellStyle(headerStyle);
            }
            int rowIdx = 1;
            for (List<String> row : failRowsWithError) {
                Row r = sheet.createRow(rowIdx++);
                for (int col = 0; col < row.size(); col++) {
                    r.createCell(col).setCellValue(row.get(col) == null ? "" : row.get(col));
                }
            }
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }
}
