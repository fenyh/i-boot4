package com.i.boot.system.base.dto;

import com.i.boot.web.core.dto.BaseIdDto;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.mybatisflex.annotation.Column;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/24 11:27
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AreaTreeAddDto extends BaseIdDto {
    @Schema(description = "父编号")
    @NotNull(message = "父编号不能为空")
    @Max(value = Integer.MAX_VALUE, message = "编号不能超过int最大值")
    @Column(value = "p_code")
    @JsonProperty("pCode")
    protected Integer parentCode;

    /**
     *
     */
    @Schema(description = "名称")
    @NotNull(message = "名称不能为空")
    @Length(max = 64, message = "名称不能超过64个字符")
    protected String name;

    /**
     *
     */
    @Schema(description = "编号")
    @NotNull(message = "编号不能为空")
    @Max(value = Integer.MAX_VALUE, message = "编号不能超过int最大值")
    protected Integer code;

    /**
     *
     */
    @Schema(description = "层级")
    @NotNull(message = "层级不能为空")
    @Max(value = Integer.MAX_VALUE, message = "编号不能超过int最大值")
    protected Integer level;
}
