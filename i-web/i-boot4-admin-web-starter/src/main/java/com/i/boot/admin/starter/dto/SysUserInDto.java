package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.annotation.ValidatedAddGroup;
import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/1 14:31
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserInDto extends BaseIdDto {
    @Serial
    private static final long serialVersionUID = -3329277760417482866L;
    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @NotEmpty(message = "用户名不能为空")
    @Length(max = 32, message = "用户名不能超过32个字符")
    private String userName;
    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    @NotEmpty(message = "用户昵称不能为空")
    @Length(max = 32, message = "用户昵称不能超过32个字符")
    private String userNickName;
    /**
     * 部门id
     */
    @Schema(description = "部门id")
    @NotNull(message = "部门id不能为空")
    private Long departmentId;
    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    @NotEmpty(message = "部门名称不能为空")
    @Length(max = 64, message = "部门名称不能超过64个字符")
    private String departmentName;
    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    @NotEmpty(message = "手机号码不能为空")
    @Length(max = 11, message = "手机号码不能超过11个字符")
    private String phoneNum;

    /**
     * 状态字段value
     */
    @Schema(description = "状态字段value")
    @NotEmpty(message = "状态字段value不能为空")
    private String dicStatus;
    /**
     * 密码
     */
    @Schema(description = "密码")
    @NotEmpty(groups = ValidatedAddGroup.class, message = "密码不能为空")
    private String psd;
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    @Schema(description = "角色列表")
    private List<Long> roles;
}
