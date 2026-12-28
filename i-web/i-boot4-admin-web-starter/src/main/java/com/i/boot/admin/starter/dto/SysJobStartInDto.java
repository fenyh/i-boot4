package com.i.boot.admin.starter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/9/17 下午11:07
 * @description :
 */
@Data
public class SysJobStartInDto {

    @Schema(description = "定时任务名称")
    @NotEmpty(message = "定时任务名称不能为空")
    @Length(max = 128, message = "定时任务名称不能超过128个字符")
    private String jobName;

}
