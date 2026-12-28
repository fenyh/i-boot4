package com.i.boot.admin.starter.scope;

import cn.dev33.satoken.stp.StpUtil;
import cn.zlinchuan.DataScopeFindRule;
import cn.zlinchuan.DataScopeInfo;
import com.i.boot.admin.starter.dto.SysUserDetailsOutDto;
import com.i.boot.admin.starter.service.SessionContext;
import com.i.boot.system.base.domain.SysDataScopeRule;
import com.i.boot.system.base.dto.SysDepartmentTreeDto;
import com.i.boot.system.base.service.SysDataScopeRuleService;
import com.i.boot.system.base.service.SysDepartmentService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : hui
 * date : 2025/11/11 17:57
 * description :
 */
@Component
public class DynamicDataScopeFinder implements DataScopeFindRule {

    @Resource
    private SysDataScopeRuleService sysDataScopeRuleService;

    @Resource
    private SessionContext sessionContext;

    @Resource
    private SysDepartmentService sysDepartmentService;

    @Override
    public List<DataScopeInfo> find(String[] keys) {

        //未登录则不过滤权限
        if (!StpUtil.isLogin()) {
            return null;
        }

        SysUserDetailsOutDto user = sessionContext.getUserInfo();
        if (user == null) {
            return Collections.emptyList();
        }

        // 从数据库查询当前用户的数据权限规则
        List<SysDataScopeRule> rules = sysDataScopeRuleService.selectByKeysAndUserOrRoleId(keys, user.getId());

        return rules.stream().map(rule -> {
            DataScopeInfo info = new DataScopeInfo();
            info.setKey(rule.getKey());
            info.setTableName(rule.getTableName());
            info.setColumnName(rule.getColumnName());
            info.setOperator(rule.getOperator());
            // 动态处理部门ID
            if ("DEPT_AND_CHILD_DATA".equals(rule.getKey())) {
                List<Long> deptIds = sysDepartmentService.queryDepartmentChildren(user.getDepartmentId())
                        .stream().map(SysDepartmentTreeDto::getId).toList();
                info.setValue(StringUtils.join(deptIds, ","));
            } else {
                info.setValue(rule.getValue());
            }
            return info;
        }).collect(Collectors.toList());
    }
}
