package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.i.boot.mybatis.LongArrayTypeHandler;
import com.mybatisflex.annotation.Column;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.util.Date;
import java.util.List;

/**
 * @author : hui
 * @date : Created in 2024/4/2 11:42
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDepartmentTreeDto extends BaseIdDto {
    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 上级部门id(顶级部门为0)
     */
    @Schema(description = "上级部门id(顶级部门为0)")
    @JsonProperty("pId")
    @Column(value = "p_id")
    private Long parentId = 0L;
    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    @NotEmpty(message = "部门名称不能为空")
    @Length(max = 64, message = "部门名称不能超过64个字符")
    private String departmentName;
    /**
     * 排序
     */
    @Schema(description = "排序")
    @Max(value = Integer.MAX_VALUE, message = "排序不能超过int最大值")
    private Integer firstSort;
    /**
     * 负责人
     */
    @Schema(description = "负责人")
    @NotEmpty(message = "负责人不能为空")
    @Length(max = 64, message = "负责人不能超过11个字符")
    private String departmentHeadName;
    /**
     * 联系电话
     */
    @NotEmpty(message = "联系电话不能为空")
    @Schema(description = "联系电话")
    @Length(max = 11, message = "联系电话不能超过11个字符")
    private String departmentHeadPhone;
    /**
     * 邮箱
     */
    @NotEmpty(message = "邮箱不能为空")
    @Schema(description = "邮箱")
    @Length(max = 128, message = "邮箱不能超过128个字符")
    private String departmentHeadMail;

    @Schema(description = "部门层级")
    private Integer level;

    @Schema(description = "部门路径")
    @Column(typeHandler = LongArrayTypeHandler.class)
    private List<Long> path;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;
}
