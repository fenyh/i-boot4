package com.i.boot.admin.starter.dto;

import com.i.boot.web.core.dto.BasePageDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : hui
 * date : 2024/11/22 09:26
 * description :
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OnlineUserListPageDto extends BasePageDto {

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户昵称")
    private String userNickName;
}
