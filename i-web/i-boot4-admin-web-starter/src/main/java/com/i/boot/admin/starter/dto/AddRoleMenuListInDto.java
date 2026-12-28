package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/5/24 17:12
 * @description :
 */
@Data
public class AddRoleMenuListInDto {

    @NotNull(message = "角色id不能为空")
    @Schema(description = "角色id")
    private Long roleId;

    @Schema(description = "菜单id，为空则清空关联")
    private List<Long> menuIds;
}
