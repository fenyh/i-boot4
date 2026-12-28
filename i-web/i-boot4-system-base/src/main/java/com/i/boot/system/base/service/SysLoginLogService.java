package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysLoginLog;
import com.i.boot.system.base.dto.LoginLogPageDto;
import com.i.boot.system.base.dto.SysLoginLogOutDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

/**
 * @author huii
 * @description 针对表【sys_login_log(登录日志)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysLoginLogService extends IService<SysLoginLog> {
    public PageResult<SysLoginLogOutDto> pageLoginLog(LoginLogPageDto dto);
}
