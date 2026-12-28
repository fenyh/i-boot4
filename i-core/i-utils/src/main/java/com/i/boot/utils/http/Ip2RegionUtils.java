package com.i.boot.utils.http;

import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.core.lang.Singleton;
import com.i.boot.utils.tuple.TupleFour;
import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.Ip2Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * IP地址查询工具类 (ip2region 3.11.1)
 * 支持IPv4和IPv6双栈查询，线程安全，高性能
 *
 * @version 1.1
 * @since 2025-11-03
 */
public class Ip2RegionUtils {
    private static final Logger log = LoggerFactory.getLogger(Ip2RegionUtils.class);
    // 数据库文件路径
    private static final String DB_V4_PATH = "ip2region_v4.xdb";
    private static final String DB_V6_PATH = "ip2region_v6.xdb";

    private static final boolean AVAILABLE = Ip2RegionUtils.class.getResource("/" + DB_V4_PATH) != null
            && Ip2RegionUtils.class.getResource("/" + DB_V6_PATH) != null;

    private Ip2RegionUtils() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 获取IP地址信息（国家、区域、省份、城市）
     *
     * @param ip IP地址
     * @return 包含国家、区域、省份、城市的元组
     */
    public static TupleFour<String, String, String, String> getIpAddrTupleFour(String ip) {
        if (!AVAILABLE) {
            return new TupleFour<>("未知", "未知", "未知", "未知");
        }
        try {
            String address = Ip2RegionUtils.getSearcher().search(ip);
            String[] split = address.split("\\|");
            return new TupleFour<>(split[0], split[1], split[2], split[3]);
        } catch (Exception e) {
            log.info("获取ip地址失败：{}", e.getMessage(), e);
            return new TupleFour<>("未知", "未知", "未知", "未知");
        }
    }

    public static String getIpAddrStr(String ip) {
        if (!AVAILABLE) {
            return "未知";
        }
        try {
            return Ip2RegionUtils.getSearcher().search(ip);
        } catch (Exception e) {
            log.info("获取ip地址失败：{}", e.getMessage(), e);
            return "未知";
        }
    }

    public static Ip2Region getSearcher() {
        return Singleton.get("Ip2RegionUtils", () -> {
            ClassPathResource resource4 = new ClassPathResource(DB_V4_PATH);
            ClassPathResource resource6 = new ClassPathResource(DB_V6_PATH);
            // 创建临时文件
            Path tempV4 = Files.createTempFile("ip2region_v4_", ".xdb");
            Path tempV6 = Files.createTempFile("ip2region_v6_", ".xdb");
            // 复制流到临时文件
            try (InputStream v4Stream = resource4.getStream();
                 InputStream v6Stream = resource6.getStream()) {
                Files.copy(v4Stream, tempV4, StandardCopyOption.REPLACE_EXISTING);
                Files.copy(v6Stream, tempV6, StandardCopyOption.REPLACE_EXISTING);
            }
            // 设置 JVM 退出时删除
            tempV4.toFile().deleteOnExit();
            tempV6.toFile().deleteOnExit();

            Config v4 = Config.custom()
                    .setCachePolicy(Config.VIndexCache)
                    .setSearchers(16)
                    .setXdbPath(tempV4.toString())
                    .asV4();
            Config v6 = Config.custom()
                    .setCachePolicy(Config.VIndexCache)
                    .setSearchers(16)
                    .setXdbPath(tempV6.toString())
                    .asV6();
            return Ip2Region.create(v4, v6);
        });
    }
}
