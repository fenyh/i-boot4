package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:13
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDepartmentPageDto extends BasePageDto {

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "状态字段value")
    private String dicStatus;
}
