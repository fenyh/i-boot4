package com.i.boot.web.core.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author : hui
 * @date : Created in 2024/3/29 23:30
 * @description :
 */
@Data
public class RsaPublicKeyDto {

    @Schema(description = "公钥")
    private String rsaPublicKey;
}
