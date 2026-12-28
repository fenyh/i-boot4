package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseCreateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 操作日志
 *
 * @TableName sys_operation_log
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_operation_log")
@Data
public class SysOperationLog extends BaseCreateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 操作模块
     */
    private String moduleName;
    /**
     * 请求地址
     */
    private String requestUri;

    /**
     * 请求方式
     */
    private String requestMethod;
    /**
     * 操作方法
     */
    private String opMethod;
    /**
     * 请求参数
     */
    private String requestParam;
    /**
     * 返回参数
     */
    private String respValue;
    /**
     * 操作状态
     */
    private String respStatus;
    /**
     * 消耗时间
     */
    private Long timeConsuming;
    /**
     * 操作地址
     */
    private String ip;
    /**
     * 操作类型
     */
    private String operationType;
    /**
     * 操作人
     */
    private String operationUserName;
    /**
     * 操作人id
     */
    private Long operationUserId;
}