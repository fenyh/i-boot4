package com.i.boot.web.core.dto;

import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.web.core.annotation.ValidatedUpdateGroup;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * @author : hui
 * @date : Created in 2022/6/23 09:43
 * @description :
 */
@Data
public class BaseIdDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1449045014397954563L;
    @NotNull(groups = ValidatedUpdateGroup.class, message = "id不能为空")
    protected Long id;

    /**
     * 手动校验id参数不能为空
     */
    public void validId() {
        if (Objects.isNull(id)) {
            throw new BusinessBaseException(5001, "id不能为空", "请求参数id为空");
        }
    }
}
