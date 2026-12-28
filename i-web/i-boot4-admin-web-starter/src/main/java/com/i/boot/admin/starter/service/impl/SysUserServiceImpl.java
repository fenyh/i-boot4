package com.i.boot.admin.starter.service.impl;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.constant.SysParamConstant;
import com.i.boot.admin.starter.domain.SysRole;
import com.i.boot.admin.starter.domain.SysUser;
import com.i.boot.admin.starter.domain.SysUserRole;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.admin.starter.mapper.SysUserMapper;
import com.i.boot.admin.starter.service.*;
import com.i.boot.cache.Cache;
import com.i.boot.utils.exception.BusinessBaseException;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.utils.http.IpUtils;
import com.i.boot.utils.password.PasswordUtils;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.dto.SysParamOutDto;
import com.i.boot.system.base.service.SysParamService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.update.UpdateChain;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author huii
 * @description 针对表【sys_user(系统用户)】的数据库操作Service实现
 * @createDate 2024-03-30 23:28:34
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser>
        implements SysUserService {

    private static final String SYS_PARAM_KEY_ADMIN_PASSWORD_ERROR_COUNT_KEY = "admin_password_error_count:";

    @Resource
    private CaptchaService captchaService;
    @Resource
    private SysUserRoleService sysUserRoleService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SessionContext sessionContext;
    @Resource
    private RSA rsa;
    @Resource
    private HttpServletRequest httpServletRequest;
    @Resource
    private SysParamService sysParamService;

    @Resource
    private Cache iCache;

    @Override
    public SysUserDetailsOutDto login(HttpServletRequest request, SysLoginUserInDto dto) {
        //1，校验图形验证码
        //2,校验用户名密码
        //3，响应用户基础信息

        Boolean checkCaptcha = captchaService.checkCaptcha(request, dto.getCaptchaKey(), dto.getCaptcha());
        if (!checkCaptcha) {
            throw new SystemBaseException(ResultEnum.CAPTCHA_ERROR.getCode(), ResultEnum.CAPTCHA_ERROR.getMsg());
        }
        SysUser sysUser = this.queryChain()
                .from(SysUser.class)
                .eq(SysUser::getUserName, dto.getUserName()).one();
        CheckUtil.isNullThrow(sysUser).throwMessage(ResultEnum.LOGIN_ERROR.getMsg());
        CheckUtil.isFalseThrow(StatusEnum.AVAILABLE.getCode().equals(sysUser.getDicStatus()))
                .throwMessage("该用户被禁用，请联系管理员");
        try {
            StpUtil.checkDisable(sysUser.getId());
        } catch (DisableServiceException e) {
            throw new BusinessBaseException(ResultEnum.DISABLE_SERVICE_TIME_EXCEPTION.getCode(),
                    StrUtil.format(ResultEnum.DISABLE_SERVICE_TIME_EXCEPTION.getMsg(), DateUtil.formatBetween(StpUtil.getDisableTime(sysUser.getId()) * 1000)));
        }

        String pw = rsa.decryptStr(dto.getPsd(), KeyType.PrivateKey);
        String password = PasswordUtils.passwordHash(PasswordUtils.getPassword(sysUser.getId(), pw));
        String pswErrorCountRedisKey = SYS_PARAM_KEY_ADMIN_PASSWORD_ERROR_COUNT_KEY + dto.getUserName();
        if (!Objects.equals(sysUser.getPsd(), password)) {
            //5分钟有效
            int currentErrorCount = Convert.toInt(iCache.incrementAndExpire(pswErrorCountRedisKey, 1L, 60L * 5), 0);
            SysParamOutDto sysParamOutDto = sysParamService.getByParamKey(SysParamConstant.SYS_PARAM_KEY_ADMIN_PASSWORD_ERROR_COUNT);
            //错误次数
            int errorCount = Convert.toInt(sysParamOutDto.getParamValue(), 5);
            //封禁时长
            Long errorDruid = Convert.toLong(sysParamOutDto.getExtra1(), 30L);
            int remainingAttempts = Math.max(errorCount - currentErrorCount, 0);
            if (currentErrorCount >= errorCount) {
                StpUtil.disable(sysUser.getId(), errorDruid * 60);
                iCache.del(pswErrorCountRedisKey);
            }

            throw new SystemBaseException(ResultEnum.LOGIN_ERROR.getCode(), ResultEnum.LOGIN_ERROR.getMsg() + "，剩余次数：" + remainingAttempts);
        }
        iCache.del(pswErrorCountRedisKey);

        sysUser.setLastLoginTime(new Date());
        sysUser.setIp(IpUtils.getIpAddr(httpServletRequest));
        this.updateById(sysUser, true);

        SysUserDetailsOutDto sysUserDetailsOutDto = BeanUtils.toBean(sysUser, SysUserDetailsOutDto.class);
        List<SysRole> roleListForUserId = sysRoleService.getRoleListForUserId(sysUser.getId());
        List<SysRoleOutDto> sysRoleOutDtoList = BeanUtils.toList(roleListForUserId, SysRoleOutDto.class);
        sysUserDetailsOutDto.setRoles(sysRoleOutDtoList);
        StpUtil.login(sysUser.getId(), dto.getRememberMe());
        sessionContext.saveUserInfo(sysUserDetailsOutDto);
        return sysUserDetailsOutDto;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean add(SysUserInDto dto) {

        long count = this.queryChain()
                .from(SysUser.class).eq(SysUser::getUserName, dto.getUserName())
                .count();
        CheckUtil.gtThrow(count, 0).throwMessage(ResultEnum.USER_EXISTS_ERROR.getMsg());
        //先解密并校验密码强度，再一次性入库
        String pw = rsa.decryptStr(dto.getPsd(), KeyType.PrivateKey);
        checkPassWordStrong(pw, dto.getUserName());
        SysUser sysUser = BeanUtils.toBean(dto, SysUser.class);
        sysUser.setPsd(PasswordUtils.passwordHash(PasswordUtils.getPassword(sysUser.getId(), pw)));
        Boolean isSave = this.save(sysUser);
        //修改角色,先删除角色关联表，在新增角色关联
        List<Long> roles = dto.getRoles();
        UpdateChain.of(SysUserRole.class)
                .from(SysUserRole.class)
                .eq(SysUserRole::getUserId, sysUser.getId())
                .remove();

        if (CollUtil.isNotEmpty(roles)) {
            List<SysUserRole> sysUserRoleList = new ArrayList<>();
            for (Long roleId : roles.stream().distinct().toList()) {
                SysUserRole sysUserRole = new SysUserRole();
                sysUserRole.setUserId(sysUser.getId());
                sysUserRole.setRoleId(roleId);
                sysUserRoleList.add(sysUserRole);
            }
            sysUserRoleService.saveBatch(sysUserRoleList);
        }

        return isSave;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean update(SysUserUpdateDto dto) {
        SysUser sysUser = BeanUtils.toBean(dto, SysUser.class);
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "用户名错误");
        }
        boolean isUpdate = this.updateById(sysUser);
        //修改角色,先删除角色关联表，在新增角色关联
        List<Long> roles = dto.getRoles();
        UpdateChain.of(SysUserRole.class)
                .from(SysUserRole.class)
                .eq(SysUserRole::getUserId, dto.getId())
                .remove();
        if (CollUtil.isNotEmpty(roles)) {
            List<SysUserRole> sysUserRoleList = new ArrayList<>();
            for (Long roleId : roles.stream().distinct().toList()) {
                SysUserRole sysUserRole = new SysUserRole();
                sysUserRole.setUserId(dto.getId());
                sysUserRole.setRoleId(roleId);
                sysUserRoleList.add(sysUserRole);
            }
            sysUserRoleService.saveBatch(sysUserRoleList);
        }
        return isUpdate;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean del(BaseValidIdIdDto dto) {
        CheckUtil.isTrueThrow(Objects.equals(RoleTypeConstant.ADMIN.getUserId(), dto.getId()))
                .throwMessage(ResultEnum.USER_CAN_NOT_DEL.getMsg());
        //关联表删除
        UpdateChain.of(SysUserRole.class)
                .from(SysUserRole.class)
                .eq(SysUserRole::getUserId, dto.getId())
                .remove();
        Boolean removed = this.removeById(dto.getId());
        //用户删除后立即踢出其全部会话
        StpUtil.logout(dto.getId());
        return removed;
    }

    @Override
    public SysUserDetailsOutDto get(BaseValidIdIdDto dto) {
        SysUser sysUser = this.getById(dto.getId());
        CheckUtil.isNullThrow(sysUser).throwMessage("该用户不存在");
        SysUserDetailsOutDto sysUserDetailsOutDto = BeanUtils.toBean(sysUser, SysUserDetailsOutDto.class);
        List<SysRole> roleListForUserId = sysRoleService.getRoleListForUserId(dto.getId());
        List<SysRoleOutDto> sysRoleOutDtoList = BeanUtils.toList(roleListForUserId, SysRoleOutDto.class);
        sysUserDetailsOutDto.setRoles(sysRoleOutDtoList);
        return sysUserDetailsOutDto;
    }

    @Override
    public PageResult<SysUserOutDto> page(SysUserPageDto dto) {
        Page<SysUserOutDto> sysUserOutDtoPage = this.queryChain().like(SysUser::getPhoneNum, dto.getPhoneNum(), StrUtil.isNotBlank(dto.getPhoneNum()))
                .from(SysUser.class)
                .like(SysUser::getDepartmentName, dto.getDepartmentName(), StrUtil.isNotBlank(dto.getDepartmentName()))
                .eq(SysUser::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .like(SysUser::getUserName, dto.getUserName(), StrUtil.isNotBlank(dto.getUserName()))
                .ge(SysUser::getCreateTime, dto.getCreateTimeStart(), Objects.nonNull(dto.getCreateTimeStart()))
                .le(SysUser::getCreateTime, dto.getCreateTimeEnd(), Objects.nonNull(dto.getCreateTimeEnd()))
                .orderBy(SysUser::getId, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysUserOutDto.class);
        return new PageResult<>(sysUserOutDtoPage);
    }

    @Override
    public Boolean reset(SysUserResetPsdInDto dto) {
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "用户名错误");
        }
        SysUser sysUser2 = this.getById(dto.getId());
        CheckUtil.isNullThrow(sysUser2).throwMessage("该用户不存在");
        String pw = rsa.decryptStr(dto.getPsd(), KeyType.PrivateKey);
        checkPassWordStrong(pw, sysUser2.getUserName());
        String passwordHash = PasswordUtils.passwordHash(PasswordUtils.getPassword(dto.getId(), pw));
        SysUser sysUser = new SysUser();
        sysUser.setId(dto.getId());
        sysUser.setPsd(passwordHash);
        boolean updated = this.updateById(sysUser);
        //重置密码后强制下线，要求使用新密码重新登录
        StpUtil.logout(dto.getId());
        return updated;
    }

    @Override
    public Boolean changeStatus(ChangeStatusInDto dto) {
        CheckUtil.isTrueThrow(Objects.equals(RoleTypeConstant.ADMIN.getUserId(), dto.getId()))
                .throwMessage(ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg());
        SysUser sysUser = new SysUser();
        sysUser.setId(dto.getId());
        sysUser.setDicStatus(dto.getDicStatus());
        boolean updated = this.updateById(sysUser);
        //禁用用户后立即踢出其全部会话
        if (updated && !StatusEnum.AVAILABLE.getCode().equals(dto.getDicStatus())) {
            StpUtil.logout(dto.getId());
        }
        return updated;
    }


    private void checkPassWordStrong(String pw, String username) {

        SysParamOutDto adminNoMatchPassWord = sysParamService.getByParamKey(SysParamConstant.SYS_PARAM_KEY_ADMIN_NOT_MATCH_PASSWORD);
        String regex = StrUtil.format(adminNoMatchPassWord.getParamValue(), username);
        boolean noMatchPassWord = ReUtil.isMatch(regex, pw);

        if (!noMatchPassWord) {
            throw new BusinessBaseException(ResultEnum.PASS_WORD_STRONG_EXCEPTION.getCode(), adminNoMatchPassWord.getRemark());
        }

        SysParamOutDto adminUserPassWord = sysParamService.getByParamKey(SysParamConstant.SYS_PARAM_KEY_ADMIN_USER_PASS_WORD);
        boolean match = ReUtil.isMatch(adminUserPassWord.getParamValue(), pw);
        if (!match) {
            throw new BusinessBaseException(ResultEnum.PASS_WORD_STRONG_EXCEPTION.getCode(), adminUserPassWord.getRemark());
        }
    }
}


