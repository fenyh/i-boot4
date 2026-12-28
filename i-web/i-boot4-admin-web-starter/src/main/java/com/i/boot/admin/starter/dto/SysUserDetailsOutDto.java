package com.i.boot.admin.starter.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/1 16:39
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysUserDetailsOutDto extends SysUserOutDto {
    private List<SysRoleOutDto> roles;
}
