package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/1 23:26
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleMangerDetailOutDto extends RoleMangerInDto {
    @Serial
    private static final long serialVersionUID = 6889948212751853736L;

    /*@Schema(description = "全部菜单")
    private List<SysMenuOutDto> menuList;*/

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;
}
