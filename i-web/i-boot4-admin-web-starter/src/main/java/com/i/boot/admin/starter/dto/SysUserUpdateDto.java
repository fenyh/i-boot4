package com.i.boot.admin.starter.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/4/1 14:36
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserUpdateDto extends SysUserInDto {

    @JsonIgnore
    @Schema(hidden = true)
    @Override
    public String getPsd() {
        return super.getPsd();
    }
}
