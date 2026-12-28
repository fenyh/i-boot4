package com.i.boot.admin.starter.configuration;

import com.i.boot.system.base.dto.SysParamOutDto;
import com.i.boot.system.base.service.SysParamService;
import com.i.boot.web.core.configuration.RsaSecretParam;
import com.i.boot.web.core.configuration.RsaSecretParamProvider;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 从系统参数表读取 secret_rsa 作为登录密码传输密钥
 *
 * @author : hui
 * date : 2026/8/23
 */
@Component
public class DbRsaSecretParamProvider implements RsaSecretParamProvider {

    private static final String SECRET_RSA_PARAM_KEY = "secret_rsa";

    @Resource
    private SysParamService sysParamService;

    @Override
    public Optional<RsaSecretParam> provide() {
        SysParamOutDto secretRsa = sysParamService.getByParamKey(SECRET_RSA_PARAM_KEY);
        if (secretRsa == null) {
            return Optional.empty();
        }
        return Optional.of(new RsaSecretParam(secretRsa.getParamValue(), secretRsa.getExtra1()));
    }
}
