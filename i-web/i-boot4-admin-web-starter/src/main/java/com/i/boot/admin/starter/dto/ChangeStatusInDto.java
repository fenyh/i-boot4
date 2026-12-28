package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BaseIdDto;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

/**
 * @author : hui
 * @date : Created in 2024/4/1 23:00
 * @description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChangeStatusInDto extends BaseIdDto {
    /**
     * 字典类型
     */
    @NotEmpty(message = "字典类型不能为空")
    @Length(max = 32, message = "字典类型不能超过32个字符")
    private String dicStatus;


}
