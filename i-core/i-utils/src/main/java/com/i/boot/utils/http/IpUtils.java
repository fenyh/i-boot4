package com.i.boot.utils.http;


import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;

/**
 * @author : hui
 * @date : Created in 2022/6/27 11:26
 * @description :
 */
public class IpUtils {
    private static final Logger log = LoggerFactory.getLogger(IpUtils.class);

    private static final String UNKNOWN = "unknown";
    private static final List<String> HEADERS = Arrays.asList("X-Real-IP", "x-forwarded-for", "Proxy-Client-IP", "WL-Proxy-Client-IP");

    public static String getLocalIp() {
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress inetAddress = inetAddresses.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof java.net.Inet4Address) {
                        return inetAddress.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            // throw new RuntimeException(e);
            log.warn("无法获取有效的IP地址：", e);
        }
        return "";
    }

    public static String getIpAddr(HttpServletRequest request) {
        for (String header : HEADERS) {
            String ipAddress = request.getHeader(header);
            if (ipAddress != null && !ipAddress.isEmpty() && !UNKNOWN.equalsIgnoreCase(ipAddress)) {
                // 处理IPv6和IPv4的逗号分隔情况，IPv6可能包含多个地址用逗号分隔
                String[] addresses = ipAddress.split(",");
                for (String addr : addresses) {
                    String validIp = validateAndReturnIpAddress(addr.trim());
                    if (StrUtil.isNotBlank(validIp)) {
                        return validIp;
                    }
                }
            }
        }

        String remoteAddr = request.getRemoteAddr();
        return validateAndReturnIpAddress(remoteAddr);
    }

    private static String validateAndReturnIpAddress(String ipAddress) {
        if (StrUtil.isBlank(ipAddress) || UNKNOWN.equalsIgnoreCase(ipAddress)) {
            return "";
        }
        try {
            InetAddress inetAddress = InetAddress.getByName(ipAddress);
            // 返回有效的IP地址，包括公网和私有IP
            return inetAddress.getHostAddress();
        } catch (UnknownHostException e) {
            // 如果无法解析为有效的IP地址，则返回原始值
            log.debug("无法解析IP地址: {}", ipAddress);
        }
        return ipAddress;
    }
}

