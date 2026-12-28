package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:01
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysMenuPageDto extends BasePageDto {
    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    private String menuName;

    @Schema(description = "状态字段value")
    private String dicStatus;
}
