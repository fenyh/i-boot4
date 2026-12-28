package com.i.boot.web.core.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author : hui
 * @date : Created in 2022/6/23 11:07
 * @description :
 */
@Getter
@AllArgsConstructor
public enum ResultEnum {
    /**
     * 通用异常
     */
    FAIL(3000, "系统异常，请稍后再试"),
    /**
     * 业务错误3开头，31为用户模块
     */
    U_ERROR(3101, "业务异常，请稍后再试"),
    LOGIN_ERROR(3102, "用户名或密码错误"),
    LOGIN_INVALID_ERROR(3103, "登录失效，请重新登录"),
    TOKEN_INVALID_ERROR(-1, "未能读取到有效Token"),
    NOT_PERMISSION_ERROR(3104, "无访问权限，请联系管理员"),
    LOGIN_NO_USER_ERROR(3105, "暂无该用户信息，需要添加请联系管理员"),
    USER_DISABLE_ERROR(3106, "该用户被禁用，请联系管理员"),
    USER_INFO_ERROR(3120, "用户信息异常，请联系管理员"),
    ENUM_NOT_HAS(3107, "枚举值不存在"),
    PARA_ERROR(3108, "参数错误"),
    CAPTCHA_ERROR(3109, "图形验证码错误"),
    FILE_SIZE_ERROR(3208, "文件大于10M，请使用分片方式上传"),
    SIGN_ERROR(3209, "签名校验不通过"),
    TIME_DIFF_ERROR(3210, "请求校验不通过，请重试"),
    PLAY_BACK_ERROR(3211, "请勿频繁操作"),
    REPEAT_ERROR(3212, "请勿重复操作"),
    CAPTCHA_EXPIRE_ERROR(3213, "图形验证码已过期，请重新获取"),
    USER_EXISTS_ERROR(3214, "用户名已存在"),
    USER_CAN_NOT_DEL(3215, "系统内置用户不允许删除"),
    ADMIN_CAN_NOT_UPDATE(3216, "系统默认超管用户不允许编辑"),
    DISABLE_SERVICE_EXCEPTION(3217, "此账号已被禁止访问服务"),
    DISABLE_SERVICE_TIME_EXCEPTION(3218, "此账号在{}时间内禁止访问服务"),
    PASS_WORD_STRONG_EXCEPTION(3219, "密码强校验不通过"),
    DATA_INTEGRITY_VIOLATION_EXCEPTION(3200, "数据库表的约束或规则校验不通过"),

    /**
     * 系统错误5开头
     */
    METHOD_NOT_SUPPORTED_ERROR(5001, "暂不支持该请求方式"),
    OUT_RATE_LIMITER_REGISTRY_MESSAGE(5002, "当前访问人数太多，请稍后再试"),
    ALL_RATE_LIMITER_REGISTRY_MESSAGE(5003, "当前访问人数太多，请稍后再试"),
    LOCK_FAILURE_EXCEPTION_MESSAGE(5004, "当前访问人数太多，请稍后再试");

    private final Integer code;
    private final String msg;

}
