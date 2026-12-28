package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/7 16:32
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserPageDto extends BasePageDto {

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "部门名称")
    private String departmentName;

    @Schema(description = "手机号码")
    private String phoneNum;

    @Schema(description = "状态字段value")
    private String dicStatus;

    @Schema(description = "创建开始时间")
    private Date createTimeStart;

    @Schema(description = "创建结束时间")
    private Date createTimeEnd;
}
