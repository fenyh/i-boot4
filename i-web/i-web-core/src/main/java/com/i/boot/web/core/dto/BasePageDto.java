package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/24 10:19
 * @description : 分页查询，第一页为1，最大条数限制为500
 */
@Data
public class BasePageDto {

    @Schema(description = "页数")
    private Integer pageIndex;

    @Schema(description = "每页数量")
    private Integer pageSize;


    public Integer getPageIndex() {
        if (Objects.isNull(pageIndex)) {
            return 1;
        }
        if (pageIndex <= 0) {
            return 1;
        }
        return pageIndex;
    }

    public Integer getPageSize() {
        if (Objects.isNull(pageSize)) {
            return 10;
        }
        if (pageSize <= 0) {
            return 10;
        }
        if (pageSize >= 500) {
            return 500;
        }
        return pageSize;
    }
}
