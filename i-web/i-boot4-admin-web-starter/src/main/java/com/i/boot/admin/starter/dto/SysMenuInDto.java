package com.i.boot.admin.starter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.web.core.dto.BaseIdDto;
import com.mybatisflex.annotation.Column;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;

/**
 * @author : hui
 * @date : Created in 2024/4/1 23:42
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysMenuInDto extends BaseIdDto {

    @Serial
    private static final long serialVersionUID = 3160580892425934544L;
    /**
     * 父id
     */
    @Schema(description = "父id,顶级为0")
    @JsonProperty("pId")
    @Column(value = "p_id")
    private Long parentId = 0L;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    @NotEmpty(message = "菜单名称不能为空")
    @Length(max = 64, message = "菜单名称不能超过64个字符")
    private String menuName;
    /**
     * 菜单图标
     */
    @Schema(description = "菜单图标")
    private String pic;
    /**
     * 排序
     */
    @Schema(description = "排序")
    @Max(value = Integer.MAX_VALUE, message = "排序不能超过int最大值")
    private Integer firstSort;
    /**
     * 权限标识
     */
    @Schema(description = "权限标识")
    @Length(max = 255, message = "权限标识不能超过255个字符")
    private String permissionMark;
    /**
     * 组件路径
     */
    @Schema(description = "组件路径")
    @Length(max = 255, message = "组件路径不能超过255个字符")
    private String modulePath;

    /**
     * 状态字段value
     */
    @NotEmpty(message = "状态字段value不能为空")
    @Schema(description = "状态字段value")
    @Length(max = 1, message = "状态字段value不能超过1个字符")
    private String dicStatus;

    /**
     * 类型字段value(菜单类型（C目录，M菜单，B按钮）)
     */
    @NotEmpty(message = "类型字段value不能为空")
    @Schema(description = "类型字段value(菜单类型（C目录，M菜单，B按钮）)")
    @Length(max = 32, message = "类型字段value不能超过32个字符")
    private String dicType;

    /**
     * 是否外链(1是，0不是)
     */
    @NotEmpty(message = "是否外链不能为空")
    @Schema(description = " 是否外链(1是，0不是)")
    @Length(max = 1, message = "是否外链不能超过1个字符")
    private String dicOuter;

    @Schema(description = " 跳转外链URL链接")
    @Length(max = 512, message = "跳转外链URL链接不能超过512个字符")
    private String outerUrl;

    /**
     * 显示字典（1显示，0隐藏）
     */
    @NotEmpty(message = "显示字典不能为空")
    @Schema(description = "显示字典（1显示，0隐藏）")
    @Length(max = 1, message = "显示字典不能超过1个字符")
    private String dicShow;
}
