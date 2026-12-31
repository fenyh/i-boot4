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
public class SysJobOutDto extends BaseIdDto {
    /**
     * 定时任务名称
     */
    @Schema(description = "定时任务名称")
    private String jobName;

    private String jobParam;

    /**
     * 定时任务描述
     */
    @Schema(description = "定时任务描述")
    private String jobDesc;

    /**
     * 定时任务状态，1开启，0关闭
     */
    @Schema(description = "定时任务开关，1开启，0关闭")
    private String dicStatus;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String jobMessage;

    /**
     * 最后一次耗时
     */
    @Schema(description = "最后一次耗时")
    private Long jobTimeConsuming;

    /**
     * 最后一次开始时间
     */
    @Schema(description = "最后一次开始时间")
    private Date jobStarTime;

    /**
     * 最后一次结束时间
     */
    @Schema(description = "最后一次结束时间")
    private Date jobEndTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * cron表达式
     */
    @Schema(description = "cron表达式")
    private String jobCron;

    /**
     * 1运行中，2运行成功，3运行失败
     */
    @Schema(description = "运行状态:1运行中，2运行成功，3运行失败")
    private String jobStatus;

    @Schema(description = "运行状态机器IP")
    private String execMachineIp;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "创建时间")
    private Date createTime;
}
