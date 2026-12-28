package com.i.boot.web.core.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.crypto.asymmetric.RSA;
import com.i.boot.web.core.dto.RsaPublicKeyDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author : hui
 * @date : Created in 2024/3/29 23:29
 * @description :
 */
@SaIgnore
@Tag(name = "RSA公钥")
@RestController
@RequestMapping("/sys/core/rsa")
public class RsaController {

    @Resource
    private RSA rsa;

    @Operation(summary = "获取RSA公钥")
    @GetMapping("/get")
    public RsaPublicKeyDto getRsaPublicKeyDto() {
        RsaPublicKeyDto dto = new RsaPublicKeyDto();
        dto.setRsaPublicKey(rsa.getPublicKeyBase64());
        return dto;
    }
}
