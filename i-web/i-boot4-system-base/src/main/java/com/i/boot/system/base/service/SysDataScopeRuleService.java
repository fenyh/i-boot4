package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysDataScopeRule;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author : hui
 * date : 2025/11/11 18:14
 * description :
 */
public interface SysDataScopeRuleService extends IService<SysDataScopeRule> {

    public List<SysDataScopeRule> selectByKeysAndUserOrRoleId(String[] keys, Long userId);
}
