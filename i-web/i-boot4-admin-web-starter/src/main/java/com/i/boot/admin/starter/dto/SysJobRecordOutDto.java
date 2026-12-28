package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/8/14 下午4:03
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysJobRecordOutDto extends BaseIdDto {
    /**
     * 定时任务名称
     */
    @Schema(description = "定时任务名称")
    private String jobName;

    /**
     * 定时任务描述
     */
    @Schema(description = "定时任务描述")
    private String jobDesc;

    /**
     * 1运行中，2运行成功，3运行失败
     */
    @Schema(description = "运行状态:1运行中，2运行成功，3运行失败")
    private String jobStatus;


    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String jobMessage;

    /**
     * 耗时
     */
    @Schema(description = "最后一次耗时")
    private Long jobTimeConsuming;

    /**
     * 开始时间
     */
    @Schema(description = "最后一次开始时间")
    private Date jobStarTime;

    /**
     * 结束时间
     */
    @Schema(description = "最后一次结束时间")
    private Date jobEndTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "执行机器IP")
    private String execMachineIp;

    /**
     * cron表达式
     */
    @Schema(description = "cron表达式")
    private String jobCron;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "创建时间")
    private Date createTime;
}
