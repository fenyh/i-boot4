package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/7 16:54
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysRolePageDto extends BasePageDto {

    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "权限字符标识（common，admin）")
    private String mark;

    @Schema(description = "状态字段value")
    private String dicStatus;


    @Schema(description = "创建开始时间")
    private Date createTimeStart;

    @Schema(description = "创建结束时间")
    private Date createTimeEnd;
}
