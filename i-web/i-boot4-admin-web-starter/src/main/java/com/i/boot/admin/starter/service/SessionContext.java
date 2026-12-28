package com.i.boot.admin.starter.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.session.SaSession;
import com.i.boot.utils.json.JsonUtil;
import com.i.boot.admin.starter.dto.SysUserDetailsOutDto;
import org.springframework.stereotype.Component;

/**
 * @author : hui
 * @date : Created in 2024/4/3 14:09
 * @description :
 */
@Component
public class SessionContext {

    public static final String USER_INFO_SESSION_KEY = "USER_INFO_SESSION_KEY";

    public void saveUserInfo(SysUserDetailsOutDto dto) {
        // Sa-Token 的 Redis 序列化器不接受会话中任意业务类型的多态反序列化。
        StpUtil.getSession().set(USER_INFO_SESSION_KEY, JsonUtil.obj2String(dto));
    }

    public SysUserDetailsOutDto getUserInfo() {
        return readUserInfo(StpUtil.getSession());
    }

    public static SysUserDetailsOutDto readUserInfo(SaSession session) {
        return JsonUtil.string2Obj(session.getString(USER_INFO_SESSION_KEY), SysUserDetailsOutDto.class);
    }

}
