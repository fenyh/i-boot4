package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/5/24 17:09
 * @description :
 */
@Data
public class RoleMenuListOutDto {

    @Schema(description = "全部菜单")
    private List<SysMenuOutDto> menuList;

    @Schema(description = "选中的菜单id")
    private List<Long> menuIds;
}
