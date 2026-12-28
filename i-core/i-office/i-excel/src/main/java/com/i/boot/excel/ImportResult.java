package com.i.boot.excel;

import java.util.Collections;
import java.util.List;

/**
 * 导入结果
 */
public class ImportResult<T> {

    /**
     * 成功行
     */
    private List<T> successRows;

    /**
     * 失败行
     */
    private List<FailRow> failRows;

    /**
     * 失败 workbook 字节（末列追加 __error__），无失败时为 null
     */
    private byte[] failWorkbookBytes;

    public ImportResult() {
        this.successRows = Collections.emptyList();
        this.failRows = Collections.emptyList();
    }

    public ImportResult(List<T> successRows, List<FailRow> failRows, byte[] failWorkbookBytes) {
        this.successRows = successRows;
        this.failRows = failRows;
        this.failWorkbookBytes = failWorkbookBytes;
    }

    public int getSuccessCount() {
        return successRows == null ? 0 : successRows.size();
    }

    public int getFailCount() {
        return failRows == null ? 0 : failRows.size();
    }

    public List<T> getSuccessRows() {
        return successRows == null ? Collections.emptyList() : Collections.unmodifiableList(successRows);
    }

    public List<FailRow> getFailRows() {
        return failRows == null ? Collections.emptyList() : Collections.unmodifiableList(failRows);
    }

    public byte[] getFailWorkbookBytes() {
        return failWorkbookBytes == null ? null : failWorkbookBytes.clone();
    }

    public void setSuccessRows(List<T> successRows) {
        this.successRows = successRows;
    }

    public void setFailRows(List<FailRow> failRows) {
        this.failRows = failRows;
    }

    public void setFailWorkbookBytes(byte[] failWorkbookBytes) {
        this.failWorkbookBytes = failWorkbookBytes == null ? null : failWorkbookBytes.clone();
    }

    // 兼容旧直接字段访问（已废弃，请使用 getter/setter）
    @Deprecated
    public List<T> getSuccessRowsInternal() {
        return successRows;
    }

    @Deprecated
    public List<FailRow> getFailRowsInternal() {
        return failRows;
    }
}
