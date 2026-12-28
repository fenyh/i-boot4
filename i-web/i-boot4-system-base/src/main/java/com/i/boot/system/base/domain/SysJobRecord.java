package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 实体类。
 *
 * @author mybatis-flex-helper automatic generation
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_job_record")
@Data
public class SysJobRecord extends BaseUpdateTimeEntity {


    /**
     * 定时任务名称
     */
    @Column(value = "job_name")
    private String jobName;

    /**
     * 定时任务描述
     */
    @Column(value = "job_desc")
    private String jobDesc;

    /**
     * RUNNING运行中，SUCCESS运行成功，FAIL运行失败
     */
    @Column(value = "job_status")
    private String jobStatus;


    /**
     * 失败原因
     */
    @Column(value = "job_message")
    private String jobMessage;

    /**
     * 耗时
     */
    @Column(value = "job_time_consuming")
    private Long jobTimeConsuming;

    /**
     * 开始时间
     */
    @Column(value = "job_star_time")
    private Date jobStarTime;

    /**
     * 结束时间
     */
    @Column(value = "job_end_time")
    private Date jobEndTime;

    /**
     * 备注
     */
    @Column(value = "remark")
    private String remark;

    /**
     * cron表达式
     */
    @Column(value = "job_cron")
    private String jobCron;

    @Column(value = "exec_machine_ip")
    private String execMachineIp;
}
