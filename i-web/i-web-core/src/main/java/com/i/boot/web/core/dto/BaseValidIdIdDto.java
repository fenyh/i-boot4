package com.i.boot.web.core.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;


/**
 * @author : hui
 * @date : Created in 2022/7/6 16:43
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaseValidIdIdDto extends BaseIdDto {
    @Serial
    private static final long serialVersionUID = -8092554787615108457L;

    @NotNull(message = "id不能为空")
    @Override
    public Long getId() {
        return super.getId();
    }

}
