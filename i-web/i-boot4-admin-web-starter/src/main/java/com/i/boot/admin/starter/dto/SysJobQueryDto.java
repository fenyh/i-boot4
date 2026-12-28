package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * @date : Created in 2024/8/15 上午9:23
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysJobQueryDto extends BasePageDto {

    @Schema(description = "定时任务名称")
    private String jobName;

    @Schema(description = "运行状态:1运行中，2运行成功，3运行失败")
    private String jobStatus;
}
