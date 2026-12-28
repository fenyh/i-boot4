package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;

/**
 * @author : hui
 * @date : Created in 2024/4/1 23:07
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleMangerInDto extends BaseIdDto {

    @Serial
    private static final long serialVersionUID = 456294689264536496L;
    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    @NotEmpty(message = "角色名称不能为空")
    @Length(max = 32, message = "角色名称不能超过32个字符")
    private String roleName;
    /**
     * 权限字符标识（common，admin）
     */
    @Schema(description = "权限字符标识（common，admin）")
    @Length(max = 32, message = "权限字符标识（common，admin）不能超过32个字符")
    private String mark = "common";
    /**
     * 排序
     */
    @Schema(description = "排序")
    @Max(value = Integer.MAX_VALUE, message = "排序不能超过int最大值")
    private Integer firstSort;

    /**
     * 状态字段value
     */
    @Schema(description = "状态字段value")
    @NotEmpty(message = "状态字段value不能为空")
    @Length(max = 32, message = "状态字段value不能超过32个字符")
    private String dicStatus;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

  /*  @Schema(description = "菜单id")
    private List<Long> menuIds;*/
}
