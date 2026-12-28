package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/1 16:41
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysRoleOutDto extends BaseIdDto {
    /**
     * 角色名称
     */
    private String roleName;
    /**
     * 权限字符标识（common，admin）
     */
    private String mark;
    /**
     * 排序
     */
    private Integer firstSort;

    /**
     * 状态字段value
     */
    private String dicStatus;
    /**
     * 备注
     */
    private String remark;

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
