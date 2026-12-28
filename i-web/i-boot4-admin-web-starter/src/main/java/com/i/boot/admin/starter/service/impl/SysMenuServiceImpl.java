package com.i.boot.admin.starter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.domain.SysMenu;
import com.i.boot.admin.starter.dto.SysMenuOutDto;
import com.i.boot.admin.starter.dto.SysMenuPageDto;
import com.i.boot.admin.starter.mapper.SysMenuMapper;
import com.i.boot.admin.starter.service.SysMenuService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.util.SqlUtil;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_menu(菜单)】的数据库操作Service实现
 * @createDate 2024-03-30 23:28:34
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu>
        implements SysMenuService {

    @Override
    public List<SysMenuOutDto> listMenu(final SysMenuPageDto dto) {
        //if (Objects.nonNull(dto) && (StrUtil.isNotBlank(dto.getMenuName()) || StrUtil.isNotBlank(dto.getDicStatus()))) {
        // return this.mapper.listMenu(dto);
        //}
        return this.queryChain()
                .like(SysMenu::getMenuName, dto.getMenuName(), StrUtil.isNotBlank(dto.getMenuName()))
                .eq(SysMenu::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .listAs(SysMenuOutDto.class);

    }

    @Override
    public List<SysMenuOutDto> queryMenuListForUserId(final Long userId) {
        return BeanUtils.toList(this.mapper.queryMenuListForUserId(userId), SysMenuOutDto.class);
    }

    @Override
    public List<String> queryMenuPermissionMarkListForUserId(final Long userId) {
        return this.mapper.queryMenuPermissionMarkListForUserId(userId);
    }

    @Override
    public List<String> queryAllMenuPermissionMarkList() {
        return this.mapper.queryAllMenuPermissionMarkList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteChildMenuById(Long id) {
        this.mapper.deleteRoleMenuByMenuTreeId(id);
        return SqlUtil.toBool(this.mapper.deleteChildMenuById(id));
    }
}

