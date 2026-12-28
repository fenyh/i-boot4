package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/3/31 22:46
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserOutDto extends BaseIdDto {

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;
    /**
     * 用户昵称
     */
    @Schema(description = "用户昵称")
    private String userNickName;
    /**
     * 部门id
     */
    @Schema(description = "部门id")
    private Long departmentId;
    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String departmentName;
    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    private String phoneNum;

    /**
     * 状态字段value
     */
    @Schema(description = "状态字段value")
    private String dicStatus;

    /**
     * 备注
     */
    @Schema(description = "备注")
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

    @Schema(description = "最后登录时间")
    private Date lastLoginTime;

    /**
     * 最后登录ip
     */
    @Schema(description = "最后登录ip")
    private String ip;
}

