package com.i.boot.web.core.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/4/8 14:37
 * @description :
 */
@Data
public class RsaStrDot {

    @NotEmpty(message = "内容不能为空")
    private String name;
}
