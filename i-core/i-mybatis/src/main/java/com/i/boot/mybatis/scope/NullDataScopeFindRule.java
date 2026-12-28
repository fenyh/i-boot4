package com.i.boot.mybatis.scope;


import cn.zlinchuan.DataScopeFindRule;
import cn.zlinchuan.DataScopeInfo;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 数据权限默认实现
 *
 * @author : hui
 */
@Slf4j
public class NullDataScopeFindRule implements DataScopeFindRule {

    public NullDataScopeFindRule() {
        log.info("NullDataScopeFindRule init");
    }

    @Override
    public List<DataScopeInfo> find(String[] strings) {
        return null;
    }
}
