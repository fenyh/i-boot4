package com.i.boot.log;

import cn.hutool.core.util.StrUtil;
import com.dtflys.forest.http.ForestRequest;
import com.dtflys.forest.interceptor.Interceptor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * @author : hui
 * @date : Created in 2024/6/14 17:25
 * @description :
 */
@Component
public class ForestHeaderLogInterceptor implements Interceptor<Object> {

    @Override
    public boolean beforeExecute(final ForestRequest request) {
        final String serialNumber = MDC.get("serialNumber");
        if (StrUtil.isNotEmpty(serialNumber)) {
            request.addHeader("serialNumber", serialNumber);
        }

        return Interceptor.super.beforeExecute(request);
    }
}
