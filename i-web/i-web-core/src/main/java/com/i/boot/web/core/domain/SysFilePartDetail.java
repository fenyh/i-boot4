package com.i.boot.web.core.domain;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Table;
import com.i.boot.mybatis.pojo.BaseCreateTimeEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 分片文件
 *
 * @TableName sys_file_part_detail
 */
@EqualsAndHashCode(callSuper = true)
@Table(value = "sys_file_part_detail")
@Data
public class SysFilePartDetail extends BaseCreateTimeEntity implements Serializable {
    @Column(ignore = true)
    private static final long serialVersionUID = 1L;


    /**
     *
     */
    private String platform;
    /**
     *
     */
    private String uploadId;
    /**
     *
     */
    private String eTag;
    /**
     *
     */
    private Integer partNumber;
    /**
     *
     */
    private Long partSize;
    /**
     *
     */
    private String hashInfo;
}