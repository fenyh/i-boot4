package com.i.boot.sms;

import org.dromara.email.jakarta.api.MailClient;
import org.dromara.email.jakarta.comm.config.MailSmtpConfig;
import org.dromara.email.jakarta.core.factory.MailFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * date : 2024/12/12 14:29
 * description :
 */
@Configuration
public class MailConfiguration {

    @Bean("uMailClient")
    @ConditionalOnProperty(value = "i-boot.mail.enable", havingValue = "true", matchIfMissing = false)
    public MailClient createMailClient(MailProperties mailProperties) {
        MailSmtpConfig mailSmtpConfig = MailSmtpConfig.builder()
                .port(mailProperties.getPort())
                .fromAddress(mailProperties.getFromAddress())
                .nickName(mailProperties.getNickName())
                .smtpServer(mailProperties.getSmtpServer())
                .username(mailProperties.getUsername())
                .password(mailProperties.getPassword())
                .isAuth(mailProperties.getIsAuth())
                .isSSL(mailProperties.getIsSSL())
                .retryInterval(mailProperties.getRetryInterval())
                .maxRetries(mailProperties.getMaxRetries())
                .build();
        MailFactory.put("I-MAIL", mailSmtpConfig);
        return MailFactory.createMailClient("I-MAIL");
    }
}
