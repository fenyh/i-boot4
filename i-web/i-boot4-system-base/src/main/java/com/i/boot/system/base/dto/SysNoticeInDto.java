package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/2 22:30
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysNoticeInDto extends BaseIdDto {

    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 255, message = "备注不能超过255个字符")
    private String remark;

    /**
     * 标题
     */
    @Schema(description = "标题")
    @Length(max = 255, message = "标题不能超过255个字符")
    private String title;

    /**
     * 公告类型key
     */
    @Schema(description = "公告类型key")
    @Length(max = 32, message = "公告类型key不能超过32个字符")
    private String dicNotice;

    /**
     * 状态字段key
     */
    @Schema(description = "状态字段key")
    @Length(max = 1, message = "状态字段key不能超过1个字符")
    private String dicStatus;
    /**
     * 内容
     */
    @Schema(description = "内容")
    @Length(max = 900, message = "内容不能超过900个字符")
    private String noticeContent;
}
