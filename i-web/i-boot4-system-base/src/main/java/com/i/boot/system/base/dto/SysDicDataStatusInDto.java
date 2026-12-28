package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BasePageDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/7 17:32
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDicDataStatusInDto extends BasePageDto {

    /**
     * 是否可用状态(1可用，0不可用)
     */
    @Schema(description = "是否可用状态(1可用，0不可用)")
    private String dicStatus;

}
