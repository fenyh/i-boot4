package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/7 18:03
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LoginLogPageDto extends BasePageDto {
    /**
     * 登录人
     */
    private String loginUserName;
    /**
     * 浏览器
     */
    private String browser;
    /**
     * 操作系统
     */
    private String operatingSystem;
    /**
     * 登录状态
     */
    private String loginStatus;
    /**
     * ip
     */
    private String ip;


    @Schema(description = "创建开始时间")
    private Date createTimeStart;

    @Schema(description = "创建结束时间")
    private Date createTimeEnd;
}
