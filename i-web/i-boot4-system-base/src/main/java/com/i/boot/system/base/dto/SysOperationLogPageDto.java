package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 18:07
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysOperationLogPageDto extends BasePageDto {

    /**
     * 操作模块
     */
    private String moduleName;

    /**
     * 操作地址
     */
    private String ip;

    /**
     * 操作人
     */
    private String operationUserName;

}
