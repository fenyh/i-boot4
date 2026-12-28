package com.i.boot.mybatis;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.i.boot.mybatis.pojo.BaseIdEntity;
import com.i.boot.mybatis.scope.DataScopeDialect;
import com.mybatisflex.annotation.InsertListener;
import com.mybatisflex.annotation.SetListener;
import com.mybatisflex.annotation.UpdateListener;
import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.audit.AuditManager;
import com.mybatisflex.core.datasource.DataSourceKey;
import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.dialect.DialectFactory;
import com.mybatisflex.core.dialect.LimitOffsetProcessor;
import com.mybatisflex.core.logicdelete.LogicDeleteProcessor;
import com.mybatisflex.core.logicdelete.impl.TimeStampLogicDeleteProcessor;
import com.mybatisflex.core.query.QueryColumnBehavior;
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * @author : hui
 * date : 2026/2/2 14:30
 * description :
 */
@Slf4j
@Configuration
public class MyBatisFlexConfiguration implements MyBatisFlexCustomizer {

    @Value("${i-boot.mybatis.audit.slow-sql-threshold:100}")
    private long slowSqlThreshold;

    @Value("${i-boot.mybatis.data-scope.enabled:false}")
    private boolean dataScopeEnabled;

    /**
     * SQL审计总开关，默认关闭；生产环境建议保持关闭以避免敏感参数进入日志
     */
    @Value("${i-boot.mybatis.audit.enabled:false}")
    private boolean auditEnabled;

    /**
     * 软删使用时间戳
     *
     * @return 软删
     */
    @Bean
    public LogicDeleteProcessor logicDeleteProcessor() {
        return new TimeStampLogicDeleteProcessor();
    }

    @Override
    public void customize(final FlexGlobalConfig flexGlobalConfig) {
        // 注册数据权限（默认关闭，通过 i-boot.mybatis.data-scope.enabled=true 开启）
        if (dataScopeEnabled) {
            DialectFactory.registerDialect(DbType.POSTGRE_SQL, new DataScopeDialect(LimitOffsetProcessor.POSTGRESQL));
            log.info("数据权限方言已注册");
        }

        // 使用 TransmittableThreadLocal 以确保在线程池异步场景下也能正确传递数据源 Key
        DataSourceKey.setThreadLocal(new TransmittableThreadLocal<>());
        // 使用内置规则自动忽略 null 和 空白字符串
        QueryColumnBehavior.setIgnoreFunction(QueryColumnBehavior.IGNORE_BLANK);
        // 为数组时为 in() ，单条为 =
        QueryColumnBehavior.setSmartConvertInToEquals(true);

        // SQL审计按配置开关启用
        AuditManager.setAuditEnable(auditEnabled);

        if (auditEnabled) {
            // 设置SQL审计收集器：超过阈值记录为info，其余debug级别减少日志量
            AuditManager.setMessageCollector(auditMessage -> {
                if (auditMessage.getElapsedTime() > slowSqlThreshold) {
                    log.info("[SQL Audit] SQL: {}, 耗时: {}ms",
                            auditMessage.getFullSql(),
                            auditMessage.getElapsedTime());
                } else {
                    log.debug("[SQL Audit] SQL: {}, 耗时: {}ms",
                            auditMessage.getFullSql(),
                            auditMessage.getElapsedTime());
                }
            });
        }

        //全局设置更新，修改事件监听
        final FlexGlobalConfig config = FlexGlobalConfig.getDefaultConfig();
        final Map<String, InsertListener> insertListenerMap = SpringUtil.getBeansOfType(InsertListener.class);
        final Map<String, UpdateListener> updateListenerMap = SpringUtil.getBeansOfType(UpdateListener.class);
        final Map<String, SetListener> setListenerMap = SpringUtil.getBeansOfType(SetListener.class);
        if (insertListenerMap != null && !insertListenerMap.isEmpty()) {
            insertListenerMap.values().forEach(it -> config.registerInsertListener(it, BaseIdEntity.class));
        }
        if (updateListenerMap != null && !updateListenerMap.isEmpty()) {
            updateListenerMap.values().forEach(it -> config.registerUpdateListener(it, BaseIdEntity.class));
        }
        if (setListenerMap != null && !setListenerMap.isEmpty()) {
            setListenerMap.values().forEach(it -> config.registerSetListener(it, BaseIdEntity.class));
        }
    }

}
