package com.i.boot.admin.starter.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.i.boot.admin.starter.annotation.OperationLog;
import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.dto.DisableUserToTimeDto;
import com.i.boot.admin.starter.dto.OnlineUserListPageDto;
import com.i.boot.admin.starter.dto.SysUserDetailsOutDto;
import com.i.boot.admin.starter.dto.SysUserOutDto;
import com.i.boot.admin.starter.service.SessionContext;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.web.core.constant.OperationLogEnum;
import com.i.boot.web.core.constant.ResultEnum;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.utils.BeanUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author : hui
 * date : 2024/11/21 10:16
 * description :
 */
@SaCheckRole(value = {"admin"})
@Tag(name = "在线用户")
@RestController
@RequestMapping("/sys/admin/online")
@ConditionalOnProperty(name = "i-boot.cache.type", havingValue = "redis", matchIfMissing = false)
public class SysOnlineUserManagerController {

    @Value("${sa-token.token-name:satoken}")
    private String sessionKey;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Operation(summary = "在线用户分页查询")
    @PostMapping("/page")
    //@UOperationLog(moduleName = "在线用户", operation = IOperationLogEnum.QUERY_PAGE)
    @SaCheckPermission("sys:online:user:page")
    public PageResult<SysUserOutDto> onlineUserList(@RequestBody @Valid OnlineUserListPageDto dto) {
        int skipCount = (dto.getPageIndex() - 1) * dto.getPageSize();
        String patternKey = sessionKey + ":login:token:" + "*";
        Iterable<String> keys = redissonClient.getKeys().getKeysByPattern(patternKey);
        List<SysUserOutDto> sysUserDetailsOutDtos = new ArrayList<>();
        for (String key : keys) {
            String uRedisTemplateString = stringRedisTemplate.opsForValue().get(key);
            SysUserDetailsOutDto detailsOutDto = SessionContext.readUserInfo(StpUtil.getSessionByLoginId(uRedisTemplateString));
            if (Objects.nonNull(detailsOutDto)) {
                sysUserDetailsOutDtos.add(BeanUtils.toBean(detailsOutDto, SysUserOutDto.class));
            }
        }
        //过滤搜索条件
        sysUserDetailsOutDtos = sysUserDetailsOutDtos.stream().filter(it -> {
            boolean userNameMatch = Objects.isNull(dto.getUserName()) ||
                    (it.getUserName() != null && it.getUserName().contains(dto.getUserName()));
            boolean userNickNameMatch = Objects.isNull(dto.getUserNickName()) ||
                    (it.getUserNickName() != null && it.getUserNickName().contains(dto.getUserNickName()));
            return userNameMatch && userNickNameMatch;
        }).toList();
        int total = sysUserDetailsOutDtos.size();
        int fromIndex = Math.min(skipCount, total);
        int toIndex = Math.min(fromIndex + dto.getPageSize(), total);
        List<SysUserOutDto> resultList = sysUserDetailsOutDtos.subList(fromIndex, toIndex);
        PageResult<SysUserOutDto> pageResult = new PageResult<>();
        pageResult.setList(resultList);
        pageResult.setPageIndex(dto.getPageIndex());
        pageResult.setPageSize(dto.getPageSize());
        pageResult.setSize(total);
        pageResult.setPages((total + dto.getPageSize() - 1) / dto.getPageSize());
        return pageResult;
    }

    @Operation(summary = "在线用户踢下线")
    @PostMapping("/kickout")
    @OperationLog(moduleName = "在线用户", operation = OperationLogEnum.CUSTOM, name = "踢下线")
    @SaCheckPermission("sys:kickout:user")
    public void kickOutUser(@RequestBody @Valid BaseValidIdIdDto dto) {
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "内置管理员禁止被踢下线");
        }
        StpUtil.kickout(dto.getId());
    }

    @Operation(summary = "在线用户封禁30分钟")
    @PostMapping("/disable")
    @OperationLog(moduleName = "在线用户", operation = OperationLogEnum.CUSTOM, name = "封禁30分钟")
    @SaCheckPermission("sys:disable:user")
    public void disableUser(@RequestBody @Valid BaseValidIdIdDto dto) {
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "内置管理员禁止被封禁");
        }
        //先踢再封
        StpUtil.kickout(dto.getId());
        StpUtil.disable(dto.getId(), 30L * 60);
    }

    @Operation(summary = "用户封禁指定时间")
    @PostMapping("/disable/time")
    @OperationLog(moduleName = "在线用户", operation = OperationLogEnum.CUSTOM, name = "封禁到指时间")
    @SaCheckPermission("sys:disable:user:time")
    public void disableUserToTime(@RequestBody @Valid DisableUserToTimeDto dto) {
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "内置管理员禁止被封禁");
        }
        Date toTime = dto.getToTime();
        long betweened = DateUtil.between(toTime, new Date(), DateUnit.SECOND);
        //先踢再封
        StpUtil.kickout(dto.getId());
        StpUtil.disable(dto.getId(), betweened);
    }

    @Operation(summary = "用户解封")
    @PostMapping("/undisable")
    @OperationLog(moduleName = "在线用户", operation = OperationLogEnum.CUSTOM, name = "在线用户解封")
    @SaCheckPermission("sys:undisable:user")
    public void untieDisableUser(@RequestBody @Valid BaseValidIdIdDto dto) {
        if (RoleTypeConstant.ADMIN.getUserId().equals(dto.getId())) {
            //内置超管用户禁止编辑
            throw new SystemBaseException(ResultEnum.ADMIN_CAN_NOT_UPDATE.getCode(), ResultEnum.ADMIN_CAN_NOT_UPDATE.getMsg(), "内置管理员禁止被封禁");
        }
        StpUtil.untieDisable(dto.getId());
    }
}
