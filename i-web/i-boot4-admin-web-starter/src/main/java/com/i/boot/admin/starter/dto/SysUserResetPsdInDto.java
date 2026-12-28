package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/1 14:31
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserResetPsdInDto extends BaseIdDto {

    /**
     * 密码
     */
    @Schema(description = "密码")
    private String psd;
}
