package com.i.boot.system.base.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 参数配置表;
 *
 * @author : http://www.chiner.pro
 * @date : 2024-3-30
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(name = "参数配置表", description = "")
public class SysParamOutDto extends SysParamInDto {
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

}