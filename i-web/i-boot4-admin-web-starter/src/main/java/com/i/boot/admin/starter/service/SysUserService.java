package com.i.boot.admin.starter.service;

import com.i.boot.admin.starter.domain.SysUser;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author huii
 * @description 针对表【sys_user(系统用户)】的数据库操作Service
 * @createDate 2024-03-30 23:28:34
 */
public interface SysUserService extends IService<SysUser> {
    /**
     * 登录
     *
     * @param request
     * @param dto
     * @return
     */
    public SysUserDetailsOutDto login(HttpServletRequest request, SysLoginUserInDto dto);

    /**
     * 新增用户
     *
     * @param dto
     */
    public Boolean add(SysUserInDto dto);

    /**
     * 修改用户
     *
     * @param dto
     * @return
     */
    public Boolean update(SysUserUpdateDto dto);

    /**
     * 删除
     *
     * @param dto
     */
    public Boolean del(BaseValidIdIdDto dto);

    public SysUserDetailsOutDto get(BaseValidIdIdDto dto);

    public PageResult<SysUserOutDto> page(SysUserPageDto dto);

    public Boolean reset(SysUserResetPsdInDto dto);

    public Boolean changeStatus(ChangeStatusInDto dto);

}
