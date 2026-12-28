package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/2 22:54
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysLoginLogOutDto extends BaseIdDto {

    /**
     * 备注
     */
    private String remark;

    /**
     * 登录人
     */
    private String loginUserName;
    /**
     * 登录人id
     */
    private String loginUserId;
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
     * 操作信息
     */
    private String operatingInfo;
    /**
     * ip
     */
    private String ip;

    private Date createTime;
}
