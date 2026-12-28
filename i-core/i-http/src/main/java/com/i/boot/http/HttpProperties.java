package com.i.boot.http;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author : hui
 * date : 2026/2/10 10:07
 * description :
 */
@ConfigurationProperties(prefix = "i.http")
@Data
public class HttpProperties {

    public static final String CLIENT_FOREST = "forest";
    public static final String CLIENT_HUTOOL = "hutool";

    private String client = CLIENT_FOREST; // 默认 forest

}
