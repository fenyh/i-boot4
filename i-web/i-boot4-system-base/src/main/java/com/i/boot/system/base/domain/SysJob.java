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
@Table(value = "sys_job")
@Data
public class SysJob extends BaseUpdateTimeEntity {


    /**
     * 定时任务名称
     */
    @Column(value = "job_name")
    private String jobName;

    @Column("job_param")
    private String jobParam;

    /**
     * 定时任务描述
     */
    @Column(value = "job_desc")
    private String jobDesc;

    /**
     * 定时任务状态，1开启，0关闭
     */
    @Column(value = "dic_status")
    private String dicStatus;

    /**
     * 失败原因
     */
    @Column(value = "job_message")
    private String jobMessage;

    /**
     * 最后一次耗时
     */
    @Column(value = "job_time_consuming")
    private Long jobTimeConsuming;

    /**
     * 最后一次开始时间
     */
    @Column(value = "job_star_time")
    private Date jobStarTime;

    /**
     * 最后一次结束时间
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

    /**
     * 1运行中，2运行成功，3运行失败
     */
    @Column(value = "job_status")
    private String jobStatus;

    @Column(value = "exec_machine_ip")
    private String execMachineIp;

}
