package com.i.boot.utils.uid;

import cn.hutool.core.date.DateUtil;
import com.github.f4b6a3.uuid.UuidCreator;

import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;

/**
 * UUID工具类
 *
 * <p>基于uuid-creator库封装各种版本的UUID生成方法，提供格式化、校验等功能</p>
 *
 * @version 1.0
 */
public class UIdV7Utils {

    private UIdV7Utils() {
        // 工具类，防止实例化
        throw new UnsupportedOperationException("工具类不能实例化");
    }

    // ==================== UUID v7 相关方法 ==================== //

    /**
     * 生成时间排序的UUIDv7
     *
     * <p>UUIDv7是基于时间戳的有序UUID，适合作为数据库主键</p>
     *
     * @return UUIDv7实例
     */
    public static UUID getUIdV7() {
        return UuidCreator.getTimeOrderedEpoch();
    }

    /**
     * 生成无连字符的UUIDv7字符串
     *
     * @return 32字符的UUID字符串
     */
    public static String getUIdV7String() {
        return getUIdV7().toString().replace("-", "");
    }

    /**
     * 生成指定时间戳的UUIDv7
     *
     * @param instant 时间戳
     * @return 指定时间的UUIDv7
     */
    public static UUID getUIdV7(Instant instant) {
        return UuidCreator.getTimeOrderedEpoch(instant);
    }

    /**
     * 移除UUID中的连字符
     *
     * @param uuid UUID实例
     * @return 无连字符的UUID字符串
     */
    public static String removeHyphens(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        return uuid.toString().replace("-", "");
    }

    /**
     * 移除UUID字符串中的连字符
     *
     * @param uuidString UUID字符串
     * @return 无连字符的UUID字符串
     */
    public static String removeHyphens(String uuidString) {
        if (uuidString == null) {
            return null;
        }
        return uuidString.replace("-", "");
    }

    /**
     * 为紧凑格式的UUID添加连字符
     *
     * @param compactUUID 无连字符的UUID字符串
     * @return 标准格式的UUID字符串
     * @throws IllegalArgumentException 如果输入格式无效
     */
    public static String addHyphens(String compactUUID) {
        if (compactUUID == null) {
            return null;
        }
        if (compactUUID.length() != 32) {
            throw new IllegalArgumentException("Invalid UUID format without hyphens");
        }
        return compactUUID.substring(0, 8) + "-" +
                compactUUID.substring(8, 12) + "-" +
                compactUUID.substring(12, 16) + "-" +
                compactUUID.substring(16, 20) + "-" +
                compactUUID.substring(20);
    }

    // ==================== 校验和解析方法 ==================== //

    /**
     * 校验字符串是否为有效的UUID格式[1,3](@ref)
     *
     * @param uuidString 待校验的字符串
     * @return 是否为有效UUID
     */
    public static boolean isValidUUID(String uuidString) {
        if (uuidString == null) {
            return false;
        }
        try {
            // 尝试解析
            UUID.fromString(uuidString);
            return true;
        } catch (IllegalArgumentException e) {
            // 检查是否为无连字符格式
            return uuidString.length() == 32 && uuidString.matches("[0-9a-fA-F]{32}");
        }
    }

    /**
     * 获取UUID的版本号
     *
     * @param uuid UUID实例
     * @return 版本号，如果无法确定返回-1
     */
    public static int getVersion(UUID uuid) {
        if (uuid == null) {
            return -1;
        }
        try {
            return uuid.version();
        } catch (UnsupportedOperationException e) {
            return -1;
        }
    }

    /**
     * 获取UUID的变体号
     *
     * @param uuid UUID实例
     * @return 变体号
     */
    public static int getVariant(UUID uuid) {
        if (uuid == null) {
            return -1;
        }
        return uuid.variant();
    }

    // ==================== 批量生成方法 ==================== //

    /**
     * 批量生成UUIDv7
     *
     * @param count 生成数量
     * @return UUID数组
     */
    public static UUID[] batchUIdV7(int count) {
        if (count < 1) {
            return new UUID[0];
        }
        UUID[] uuids = new UUID[count];
        for (int i = 0; i < count; i++) {
            uuids[i] = getUIdV7();
        }
        return uuids;
    }

    /**
     * 批量生成无连字符的UUIDv7字符串
     *
     * @param count 生成数量
     * @return UUID字符串数组
     */
    public static String[] batchUIdV7String(int count) {
        UUID[] uuids = batchUIdV7(count);
        return Arrays.stream(uuids)
                .map(UIdV7Utils::removeHyphens)
                .toArray(String[]::new);
    }

    /**
     * 生成短UUID（前16字符）
     *
     * @return 短UUID字符串
     */
    public static String getShortUId() {
        return removeHyphens(getUIdV7()).substring(0, 16);
    }

    // ==================== 实用工具方法 ==================== //

    /**
     * 将UUID转换为字节数组
     *
     * @param uuid UUID实例
     * @return 16字节的数组
     */
    public static byte[] toBytes(UUID uuid) {
        if (uuid == null) {
            return new byte[0];
        }
        long mostSigBits = uuid.getMostSignificantBits();
        long leastSigBits = uuid.getLeastSignificantBits();
        byte[] bytes = new byte[16];

        for (int i = 0; i < 8; i++) {
            bytes[i] = (byte) (mostSigBits >>> 8 * (7 - i));
        }
        for (int i = 8; i < 16; i++) {
            bytes[i] = (byte) (leastSigBits >>> 8 * (7 - i));
        }

        return bytes;
    }

    /**
     * 从字节数组创建UUID
     *
     * @param bytes 16字节的数组
     * @return UUID实例
     * @throws IllegalArgumentException 如果字节数组长度不为16
     */
    public static UUID fromBytes(byte[] bytes) {
        if (bytes == null || bytes.length != 16) {
            throw new IllegalArgumentException("字节数组长度必须为16");
        }

        long mostSigBits = 0;
        long leastSigBits = 0;

        for (int i = 0; i < 8; i++) {
            mostSigBits = (mostSigBits << 8) | (bytes[i] & 0xff);
        }
        for (int i = 8; i < 16; i++) {
            leastSigBits = (leastSigBits << 8) | (bytes[i] & 0xff);
        }

        return new UUID(mostSigBits, leastSigBits);
    }

    /**
     * 获取UUID的时间戳（仅对时间相关版本有效）
     *
     * @param uuid UUID实例
     * @return 时间戳，如果不是时间相关版本返回-1
     */
    public static long getUidV7Timestamp(UUID uuid) {
        if (uuid == null) {
            return -1;
        }
        int version = uuid.version();
        if (version == 7) {
            // 对于时间相关版本，尝试提取时间戳
            long mostSignificantBits = uuid.getMostSignificantBits();
            return (mostSignificantBits >>> 16) & 0x0000FFFFFFFFFFFFL;
        }

        throw new IllegalArgumentException("Not V7 or Invalid UUID string: " + uuid);
    }

    /**
     * 获取UUID的创建时间 yyyy-MM-dd HH:mm:ss（仅对时间相关版本有效）
     *
     * @param uuid
     * @return
     */
    public static String getUidV7DateTime(UUID uuid) {
        return DateUtil.format(DateUtil.date(getUidV7Timestamp(uuid)), "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 从无连字符的UUID字符串创建UUID
     *
     * @param uIdV7String
     * @return
     */
    public static UUID fromUIdV7String(String uIdV7String) {
        return fromStringFlexible(uIdV7String);
    }

    /**
     * 更严谨的转换方法，同时支持带连字符和不带连字符的字符串。
     *
     * @param uuidString UUID字符串，可以是标准格式或紧凑格式
     * @return UUID对象
     * @throws IllegalArgumentException 如果字符串格式无效
     */
    public static UUID fromStringFlexible(String uuidString) {
        if (uuidString == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }
        // 移除所有连字符，统一处理
        String compact = uuidString.replace("-", "");
        if (compact.length() != 32) {
            throw new IllegalArgumentException("Invalid UUID string: " + uuidString);
        }
        // 重新格式化为标准格式
        String standardFormat = compact.replaceFirst(
                "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                "$1-$2-$3-$4-$5"
        );
        return UUID.fromString(standardFormat);
    }

    /**
     * 将无连字符的UUID字符串转换为UUID对象。
     * 例如，将 "550e8400e29b41d4a716446655440000" 转换为 UUID 对象。
     *
     * @param uuidWithoutHyphens 无连字符的UUID字符串（32个十六进制字符）
     * @return 对应的UUID对象
     * @throws IllegalArgumentException 如果字符串格式无效
     */
    public static UUID fromCompactString(String uuidWithoutHyphens) {
        if (uuidWithoutHyphens == null || uuidWithoutHyphens.length() != 32) {
            throw new IllegalArgumentException("Invalid UUID string: " + uuidWithoutHyphens);
        }
        // 将无连字符的格式转换为标准格式：xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
        String standardUuidString = uuidWithoutHyphens.replaceFirst(
                "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})",
                "$1-$2-$3-$4-$5"
        );
        return UUID.fromString(standardUuidString);
    }

}