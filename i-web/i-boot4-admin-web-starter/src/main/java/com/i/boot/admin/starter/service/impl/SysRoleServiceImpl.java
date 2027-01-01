package com.i.boot.admin.starter.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.configuration.AdminMenuPolicy;
import com.i.boot.admin.starter.constant.RoleTypeConstant;
import com.i.boot.admin.starter.domain.SysRole;
import com.i.boot.admin.starter.domain.SysRoleMenu;
import com.i.boot.admin.starter.domain.SysUser;
import com.i.boot.admin.starter.domain.SysUserRole;
import com.i.boot.admin.starter.domain.table.SysRoleMenuTableDef;
import com.i.boot.admin.starter.dto.*;
import com.i.boot.admin.starter.mapper.SysRoleMapper;
import com.i.boot.admin.starter.service.*;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.web.core.dto.BasePageDto;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author huii
 * @description 针对表【sys_role(系统角色)】的数据库操作Service实现
 * @createDate 2024-03-30 23:28:34
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole>
        implements SysRoleService {

    @Resource
    private SysRoleMenuService sysRoleMenuService;

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private AdminMenuPolicy menuPolicy;

    @Resource
    private SysUserRoleService sysUserRoleService;

    @Resource
    private SessionContext sessionContext;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addRole(RoleMangerInDto dto) {
        Long count = this.queryChain()
                .from(SysRole.class).eq(SysRole::getRoleName, dto.getRoleName()).count();
        CheckUtil.gtThrow(count, 0)
                .throwMessage("角色名称已存在");
        SysRole sysRole = BeanUtils.toBean(dto, SysRole.class);
        return this.save(sysRole);
    }

    @Override
    public Boolean updateRole(RoleMangerInDto dto) {
        SysRole existingRole = this.getById(dto.getId());
        CheckUtil.isNullThrow(existingRole).throwMessage("角色不存在");
        if (Objects.equals(RoleTypeConstant.ADMIN.getCode(), existingRole.getMark())
                || Objects.equals(RoleTypeConstant.ADMIN.getCode(), existingRole.getRoleName())) {
            throw new SystemBaseException("内置管理员角色不允许修改");
        }
        long count = this.queryChain()
                .from(SysRole.class)
                .eq(SysRole::getRoleName, dto.getRoleName())
                .ne(SysRole::getId, dto.getId()).count();
        CheckUtil.gtThrow(count, 0)
                .throwMessage("角色名称已存在");

        SysRole sysRole = BeanUtils.toBean(dto, SysRole.class);
        return this.updateById(sysRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delRole(BaseValidIdIdDto dto) {
        SysRole sysRole = this.getById(dto.getId());

        CheckUtil.isNullThrow(sysRole).throwMessage("角色不存在");

        CheckUtil.equalsThrow(RoleTypeConstant.ADMIN.getCode(), sysRole.getRoleName())
                .throwMessage("内置管理员角色不允许修改");

        //判断角色下是否有用户，有的话也不能删除角色
        long count = QueryChain.of(SysUserRole.class)
                .from(SysUserRole.class)
                .eq(SysUserRole::getRoleId, dto.getId())
                .count();

        CheckUtil.gtThrow(count, 0)
                .throwMessage("角色下有用户，不能删除");

        // 角色关联的菜单也需要删除
        UpdateChain.of(SysRoleMenu.class)
                .from(SysRoleMenu.class)
                .eq(SysRoleMenu::getRoleId, dto.getId())
                .remove();
        return this.removeById(dto.getId());
    }

    @Override
    public RoleMangerDetailOutDto getRoleInfo(BaseValidIdIdDto dto) {
        SysRole sysRole = this.getById(dto.getId());
        CheckUtil.isNullThrow(sysRole).throwMessage("角色不存在");
        return BeanUtils.toBean(sysRole, RoleMangerDetailOutDto.class);
    }

    @Override
    public PageResult<SysRoleOutDto> pageRoleInfo(SysRolePageDto dto) {

        Page<SysRoleOutDto> sysRoleOutDtoPage = this.queryChain()
                .from(SysRole.class)
                .eq(SysRole::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .like(SysRole::getRoleName, dto.getRoleName(), StrUtil.isNotBlank(dto.getRoleName()))
                .like(SysRole::getMark, dto.getMark(), StrUtil.isNotBlank(dto.getMark()))
                .ge(SysRole::getCreateTime, dto.getCreateTimeStart(), Objects.nonNull(dto.getCreateTimeStart()))
                .le(SysRole::getCreateTime, dto.getCreateTimeEnd(), Objects.nonNull(dto.getCreateTimeEnd()))
                //取用户标识
                .ne(
                        SysRole::getMark, RoleTypeConstant.ADMIN.getCode(), !Objects.equals(RoleTypeConstant.ADMIN.getUserId(), sessionContext.getUserInfo().getId()))
                .orderBy(SysRole::getFirstSort, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysRoleOutDto.class);
        return new PageResult<>(sysRoleOutDtoPage);
    }

    @Override
    public List<SysRoleOutDto> listRoleInfo() {
        return this.queryChain().eq(SysRole::getDicStatus, StatusEnum.AVAILABLE.getCode())
                .ne(
                        SysRole::getMark, RoleTypeConstant.ADMIN.getCode(), !Objects.equals(RoleTypeConstant.ADMIN.getUserId(), sessionContext.getUserInfo().getId()))
                .orderBy(SysRole::getFirstSort, false).listAs(SysRoleOutDto.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean roleAddUser(RoleAddUserInDto dto) {
        UpdateChain.of(SysUserRole.class)
                .from(SysUserRole.class)
                .eq(SysUserRole::getRoleId, dto.getId()).remove();
        if (CollUtil.isNotEmpty(dto.getUserIds())) {
            List<SysUserRole> sysUserRoleList = new ArrayList<>();
            dto.getUserIds().stream().distinct().forEach(it -> {
                SysUserRole sysUserRole = new SysUserRole();
                sysUserRole.setRoleId(dto.getId());
                sysUserRole.setUserId(it);
                sysUserRoleList.add(sysUserRole);
            });
            return sysUserRoleService.saveBatch(sysUserRoleList);
        }
        return true;
    }

    @Override
    public PageResult<SysUserOutDto> roleListUser(BaseValidIdIdDto dto, BasePageDto pageDto) {
        Page<SysUserOutDto> page = QueryChain.of(SysUser.class)
                .from(SysUser.class)
                .in(SysUser::getId, QueryWrapper.create()
                        .select(SysUserRole::getUserId)
                        .from(SysUserRole.class)
                        .eq(SysUserRole::getRoleId, dto.getId()))
                .orderBy(SysUser::getId, true)
                .pageAs(new Page<>(pageDto.getPageIndex(), pageDto.getPageSize()), SysUserOutDto.class);
        return new PageResult<>(page);
    }

    @Override
    public List<SysRole> getRoleListForUserId(Long userId) {
        return this.mapper.getRoleListForUserId(userId);
    }

    @Override
    public List<String> getRoleMarkListForUserId(Long userId) {
        return this.mapper.getRoleMarkListForUserId(userId);
    }

    @Override
    public List<String> getAllRoleMarkList() {
        return this.mapper.getAllRoleMarkList();
    }

    @Override
    public RoleMenuListOutDto getRoleMenuList(BaseValidIdIdDto dto) {
        RoleMenuListOutDto listOutDto = new RoleMenuListOutDto();
        List<SysMenuOutDto> menus = assignableMenus(dto.getId());
        listOutDto.setMenuList(menus);
        List<Long> collected = QueryChain.of(SysRoleMenu.class)
                .select(SysRoleMenuTableDef.SYS_ROLE_MENU.MENU_ID)
                .from(SysRoleMenu.class)
                .eq(SysRoleMenu::getRoleId, dto.getId())
                .list()
                .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
        listOutDto.setMenuIds(menus.stream().map(SysMenuOutDto::getId).filter(collected::contains).toList());
        return listOutDto;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addRoleMenuList(AddRoleMenuListInDto dto) {
        List<Long> allowed = assignableMenus(dto.getRoleId()).stream().map(SysMenuOutDto::getId).toList();
        if (dto.getMenuIds() != null && !allowed.containsAll(dto.getMenuIds())) {
            throw new SystemBaseException("包含当前角色不可授权的菜单，请刷新后重试");
        }
        // 临时关闭的功能不参与本次授权，保留原有关联。
        if (allowed.isEmpty()) return true;
        UpdateChain.of(SysRoleMenu.class)
                .from(SysRoleMenu.class)
                .eq(SysRoleMenu::getRoleId, dto.getRoleId())
                .in(SysRoleMenu::getMenuId, allowed)
                .remove();
        if (CollUtil.isNotEmpty(dto.getMenuIds())) {
            List<SysRoleMenu> sysRoleMenus = new ArrayList<>();
            for (Long menuId : dto.getMenuIds().stream().distinct().toList()) {
                SysRoleMenu sysRoleMenu = new SysRoleMenu();
                sysRoleMenu.setRoleId(dto.getRoleId());
                sysRoleMenu.setMenuId(menuId);
                sysRoleMenus.add(sysRoleMenu);
            }
            return sysRoleMenuService.saveBatch(sysRoleMenus);
        }
        return true;
    }

    private List<SysMenuOutDto> assignableMenus(Long roleId) {
        SysRole role = getById(roleId);
        CheckUtil.isNullThrow(role).throwMessage("角色不存在");
        return menuPolicy.available(BeanUtils.toList(sysMenuService.list(), SysMenuOutDto.class),
                RoleTypeConstant.ADMIN.getCode().equals(role.getMark()));
    }
}



