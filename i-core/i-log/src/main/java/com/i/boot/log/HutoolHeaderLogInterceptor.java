package com.i.boot.log;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpBase;
import cn.hutool.http.HttpInterceptor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * @author : hui
 * @date : Created in 2024/6/14 17:30
 * @description :
 */
@Component
public class HutoolHeaderLogInterceptor implements HttpInterceptor {
    @Override
    public void process(final HttpBase httpObj) {
        final String serialNumber = MDC.get("serialNumber");
        if (StrUtil.isNotEmpty(serialNumber)) {
            httpObj.header("serialNumber", serialNumber);
        }
    }
}
