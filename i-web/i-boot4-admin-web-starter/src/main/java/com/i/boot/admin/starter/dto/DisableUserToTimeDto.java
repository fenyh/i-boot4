package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseValidIdIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * date : 2024/11/21 14:27
 * description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DisableUserToTimeDto extends BaseValidIdIdDto {

    @NotNull(message = "封禁时间不能为空")
    @Future
    @Schema(description = "封禁到指定时间")
    private Date toTime;
}
