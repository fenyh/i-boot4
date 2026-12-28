package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/2 23:00
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysOperationLogOutDto extends BaseIdDto {

    @Serial
    private static final long serialVersionUID = -3129702517338945704L;
    /**
     * 备注
     */
    private String remark;

    /**
     * 操作模块
     */
    private String moduleName;
    /**
     * 请求方式
     */
    private String requestMethod;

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

    private Date createTime;
}
