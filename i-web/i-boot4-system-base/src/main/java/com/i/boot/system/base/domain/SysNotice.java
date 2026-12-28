package com.i.boot.system.base.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseUpdateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 系统公告表
 *
 * @TableName sys_notice
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_notice")
@Data
public class SysNotice extends BaseUpdateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;

    /**
     * 备注
     */
    private String remark;

    /**
     * 标题
     */
    private String title;

    /**
     * 公告类型key
     */
    private String dicNotice;

    /**
     * 状态字段key
     */
    private String dicStatus;
    /**
     * 内容
     */
    private String noticeContent;
}