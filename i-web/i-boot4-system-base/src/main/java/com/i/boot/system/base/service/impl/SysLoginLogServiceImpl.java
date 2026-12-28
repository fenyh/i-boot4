package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.system.base.domain.SysLoginLog;
import com.i.boot.system.base.dto.LoginLogPageDto;
import com.i.boot.system.base.dto.SysLoginLogOutDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysLoginLogMapper;
import com.i.boot.system.base.service.SysLoginLogService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author huii
 * @description 针对表【sys_login_log(登录日志)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog>
        implements SysLoginLogService {

    @Override
    public PageResult<SysLoginLogOutDto> pageLoginLog(LoginLogPageDto dto) {

        Page<SysLoginLogOutDto> sysLoginLogOutDtoPage = this.queryChain()
                .from(SysLoginLog.class)
                .like(SysLoginLog::getLoginUserName, dto.getLoginUserName(), StrUtil.isNotBlank(dto.getLoginUserName()))
                .like(SysLoginLog::getBrowser, dto.getBrowser(), StrUtil.isNotBlank(dto.getBrowser()))
                .like(SysLoginLog::getOperatingSystem, dto.getOperatingSystem(), StrUtil.isNotBlank(dto.getOperatingSystem()))
                .eq(SysLoginLog::getLoginStatus, dto.getLoginStatus(), StrUtil.isNotBlank(dto.getLoginStatus()))
                .like(SysLoginLog::getIp, dto.getIp(), StrUtil.isNotBlank(dto.getIp()))
                .ge(SysLoginLog::getCreateTime, dto.getCreateTimeStart(), Objects.nonNull(dto.getCreateTimeStart()))
                .le(SysLoginLog::getCreateTime, dto.getCreateTimeEnd(), Objects.nonNull(dto.getCreateTimeEnd()))
                .orderBy(SysLoginLog::getCreateTime, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysLoginLogOutDto.class);
        return new PageResult<>(sysLoginLogOutDtoPage);
    }
}




