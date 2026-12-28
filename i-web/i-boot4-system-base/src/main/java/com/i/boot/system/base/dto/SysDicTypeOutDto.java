package com.i.boot.system.base.dto;

import com.i.boot.web.core.constant.IsSystemEnum;
import com.i.boot.web.core.constant.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * @author : hui
 * @date : Created in 2024/4/1 17:46
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysDicTypeOutDto extends SysDicTypeInDto {

    private String dicStatusName;

    private String isSystemName;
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

    public String getDicStatusName() {
        return StatusEnum.getMsg(this.getDicStatus());
    }

    public String getIsSystemName() {
        return IsSystemEnum.getMsg(this.getIsSystem());
    }
}
