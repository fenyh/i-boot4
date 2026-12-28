package com.i.boot.system.base.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/2 23:01
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysOperationLogDetailsOutDto extends SysOperationLogOutDto {

    /**
     * 请求参数
     */
    private String requestParam;
    /**
     * 返回参数
     */
    private String respValue;

    /**
     * 请求地址
     */
    private String requestUri;

    /**
     * 操作方法
     */
    private String opMethod;
}
