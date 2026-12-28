package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseCreateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 登录日志
 *
 * @TableName sys_login_log
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_login_log")
@Data
public class SysLoginLog extends BaseCreateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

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
     * 登录信息
     */
    private String operatingInfo;
    /**
     * ip
     */
    private String ip;

    /**
     * 消耗时间
     */
    private Long timeConsuming;
}