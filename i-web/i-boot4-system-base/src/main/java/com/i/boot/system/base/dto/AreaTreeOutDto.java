package com.i.boot.system.base.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @TableName area_tree
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AreaTreeOutDto extends AreaTreeAddDto implements Serializable {

    @Schema(description = "层级树")
    private Integer levelTree;

    @Schema(description = "路径")
    private String path;
}