package com.i.boot.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author : hui
 * date : 2024/12/12 14:15
 * description :
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "i-boot.mail")
public class MailProperties {
    /**
     * 是否开启ssl 默认开启
     */
    private String isSSL = "false";
    /**
     * 是否开启验证 默认开启
     */
    private String isAuth = "true";
    /**
     * 重试间隔（单位：秒），默认为5秒
     */
    private Integer retryInterval = 5;
    /**
     * 重试次数，默认为1次
     */
    private Integer maxRetries = 1;
    /**
     * 端口号
     */
    private String port = "25";
    /**
     * 发件人地址
     */
    private String fromAddress;
    /**
     * 发送人昵称
     */
    private String nickName;
    /**
     * 服务器地址
     */
    private String smtpServer;
    /**
     * 账号
     */
    private String username;
    /**
     * 密码
     */
    private String password;
}
