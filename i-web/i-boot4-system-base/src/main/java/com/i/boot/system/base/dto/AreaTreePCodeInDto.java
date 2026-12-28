package com.i.boot.system.base.dto;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/4/24 11:27
 * @description :
 */
@Data
public class AreaTreePCodeInDto {
    @Parameter(description = "父编号")
    private Long parentCode;
}
