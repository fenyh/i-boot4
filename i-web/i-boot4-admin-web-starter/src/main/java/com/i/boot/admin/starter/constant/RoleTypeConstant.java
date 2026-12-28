package com.i.boot.admin.starter.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author : hui
 * @date : Created in 2024/3/30 12:23
 * @description :
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
public enum RoleTypeConstant {

    /**
     * 超级管理员，系统默认初始化
     */
    ADMIN("admin", 1L, "超级管理员"),
    /**
     * 管理后台添加的都为普通管理员角色
     */
    COMMON("common", 0L, "普通管理员");

    private String code;

    private Long userId;

    private String message;


}
