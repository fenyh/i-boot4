package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseValidIdIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/2 09:16
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RoleAddUserInDto extends BaseValidIdIdDto {

    @Schema(description = "用户id列表，为空则清空所有")
    private List<Long> userIds;
}
