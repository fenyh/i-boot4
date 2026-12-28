package com.i.boot.utils.password;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;

/**
 * @author : hui
 * @date : Created in 2022/7/8 14:49
 * @description :
 */
public final class PasswordUtils {
    /**
     * 获取密码原串
     *
     * @param id
     * @param password
     * @return
     */
    public static String getPassword(Long id, String password) {
        return StrUtil.format("{}_{}_{}", id, password, StrUtil.reverse(password));
    }

    /**
     * 密码密文
     *
     * @param password
     * @return
     */
    public static String passwordHash(String password) {
        return MD5.create().digestHex(password);
    }
}
