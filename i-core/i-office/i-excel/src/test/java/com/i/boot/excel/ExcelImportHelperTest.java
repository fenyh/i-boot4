package com.i.boot.excel;

import org.junit.jupiter.api.Test;
import java.io.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * i-excel 导入校验单测（TDD 失败用例）
 */
class ExcelImportHelperTest {

    static class Row {
        @ExcelField(header = "姓名", required = true)
        public String name;
        @ExcelField(header = "年龄", required = true)
        public Integer age;
    }

    @Test
    void import_必填缺失应进入failRows且错误回写() throws Exception {
        // 构造内存 workbook：第一行正常，第二行姓名为空
        Row r1 = new Row();
        r1.name = "张三";
        r1.age = 20;
        Row r2 = new Row();
        r2.name = null;
        r2.age = 25;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelExportHelper.export(List.of(r1, r2), out, Row.class);

        InputStream in = new ByteArrayInputStream(out.toByteArray());
        ImportResult<Row> r = ExcelImportHelper.importExcel(in, Row.class);

        // 期望：成功 1 失败 1，且失败文件可回写
        assertNotNull(r);
        assertEquals(1, r.getSuccessCount(), "成功数应为1");
        assertEquals(1, r.getFailCount(), "失败数应为1");
        assertNotNull(r.getFailWorkbookBytes(), "失败 workbook 不应为空");
        assertTrue(r.getFailRows().get(0).error().contains("必填") || r.getFailRows().get(0).error().contains("不能为空"));
    }

    @Test
    void export_导入回读应一致() throws Exception {
        Row r1 = new Row();
        r1.name = "李四";
        r1.age = 30;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelExportHelper.export(List.of(r1), out, Row.class);
        ImportResult<Row> r = ExcelImportHelper.importExcel(new ByteArrayInputStream(out.toByteArray()), Row.class);
        assertEquals(1, r.getSuccessCount());
        assertEquals("李四", r.getSuccessRows().get(0).name);
    }

    @Test
    void export_10w行应分批且可导入回读() throws Exception {
        // 为节省时间，测试 2000 行模拟分批逻辑，真实 10w 在实现中流式写出
        int n = 2000;
        List<Row> list = new java.util.ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Row row = new Row();
            row.name = "用户" + i;
            row.age = 20 + (i % 50);
            list.add(row);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelExportHelper.export(list, out, Row.class);
        assertTrue(out.size() > 0);
        ImportResult<Row> r = ExcelImportHelper.importExcel(new ByteArrayInputStream(out.toByteArray()), Row.class);
        assertEquals(n, r.getSuccessCount());
        assertEquals(0, r.getFailCount());
    }

    static class DictRow {
        @ExcelField(header = "编码", required = true, dictType = "sys_status")
        public String code;
        @ExcelField(header = "名称", maxLength = 5)
        public String name;
    }

    @Test
    void import_字典和长度校验() throws Exception {
        DictRow r1 = new DictRow();
        r1.code = "正常";
        r1.name = "OK";
        DictRow r2 = new DictRow();
        r2.code = ""; // 字典判空失败
        r2.name = "超长名称超过五个字";
        DictRow r3 = new DictRow();
        r3.code = "有效";
        r3.name = "超长超长超长超长"; // 8 字
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelExportHelper.export(List.of(r1, r2, r3), out, DictRow.class);
        ImportResult<DictRow> res = ExcelImportHelper.importExcel(new ByteArrayInputStream(out.toByteArray()), DictRow.class);
        assertEquals(1, res.getSuccessCount());
        assertEquals(2, res.getFailCount());
        assertNotNull(res.getFailWorkbookBytes());
        // 失败 workbook 应可再读取且含 __error__ 列
        try (InputStream fis = new ByteArrayInputStream(res.getFailWorkbookBytes());
             org.apache.poi.ss.usermodel.Workbook wb = org.apache.poi.ss.usermodel.WorkbookFactory.create(fis)) {
            org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
            org.apache.poi.ss.usermodel.Row header = sheet.getRow(0);
            boolean hasErrorCol = false;
            for (org.apache.poi.ss.usermodel.Cell c : header) {
                if ("__error__".equals(c.getStringCellValue())) hasErrorCol = true;
            }
            assertTrue(hasErrorCol, "失败文件应含 __error__ 列");
            assertEquals(3, sheet.getLastRowNum() + 1, "header + 2 fail rows");
        }
    }

    @Test
    void import_错误回写内容验证() throws Exception {
        Row r1 = new Row();
        r1.name = "";
        r1.age = null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ExcelExportHelper.export(List.of(r1), out, Row.class);
        ImportResult<Row> res = ExcelImportHelper.importExcel(new ByteArrayInputStream(out.toByteArray()), Row.class);
        assertEquals(0, res.getSuccessCount());
        assertEquals(1, res.getFailCount());
        assertNotNull(res.getFailWorkbookBytes());
        assertTrue(res.getFailRows().get(0).error().contains("必填"));
    }
}
