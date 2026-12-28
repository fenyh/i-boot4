package com.i.boot.admin.starter.domain;

import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统用户
 *
 * @TableName sys_user
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_user")
@Data
public class SysUser extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String userName;
    /**
     * 用户昵称
     */
    private String userNickName;
    /**
     * 部门id
     */
    private Long departmentId;
    /**
     * 部门名称
     */
    private String departmentName;
    /**
     * 手机号码
     */
    private String phoneNum;

    /**
     * 状态字段value
     */
    private String dicStatus;
    /**
     * 密码
     */
    private String psd;
    /**
     * 备注
     */
    private String remark;
    /**
     * 最后登录时间
     */
    private Date lastLoginTime;
    /**
     * 最后登录ip
     */
    private String ip;
}