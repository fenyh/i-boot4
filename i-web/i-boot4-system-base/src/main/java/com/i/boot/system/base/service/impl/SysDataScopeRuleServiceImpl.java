package com.i.boot.system.base.service.impl;

import com.i.boot.system.base.domain.SysDataScopeRule;
import com.i.boot.system.base.mapper.SysDataScopeRuleMapper;
import com.i.boot.system.base.service.SysDataScopeRuleService;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author : hui
 * date : 2025/11/11 18:16
 * description :
 */
@Service
public class SysDataScopeRuleServiceImpl extends ServiceImpl<SysDataScopeRuleMapper, SysDataScopeRule>
        implements SysDataScopeRuleService {
    @Override
    public List<SysDataScopeRule> selectByKeysAndUserOrRoleId(String[] keys, Long userId) {
        return this.mapper.selectByKeysAndUserOrRoleId(keys, userId);
    }
}
