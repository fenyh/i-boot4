package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.system.base.domain.SysOperationLog;
import com.i.boot.system.base.dto.SysOperationLogOutDto;
import com.i.boot.system.base.dto.SysOperationLogPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysOperationLogMapper;
import com.i.boot.system.base.service.SysOperationLogService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.i.boot.system.base.domain.table.SysOperationLogTableDef;
import org.springframework.stereotype.Service;

/**
 * @author huii
 * @description 针对表【sys_operation_log(操作日志)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog>
        implements SysOperationLogService {

    @Override
    public PageResult<SysOperationLogOutDto> pageOperationLog(SysOperationLogPageDto dto) {

        Page<SysOperationLogOutDto> sysOperationLogOutDtoPage = this.queryChain()
                .select(SysOperationLogTableDef.SYS_OPERATION_LOG.ID,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.IP,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.CREATE_TIME,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.MODULE_NAME,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.RESP_STATUS,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.OPERATION_TYPE,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.REQUEST_METHOD,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.TIME_CONSUMING,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.OPERATION_USER_ID,
                        SysOperationLogTableDef.SYS_OPERATION_LOG.OPERATION_USER_NAME)
                .from(SysOperationLog.class)
                .like(SysOperationLog::getModuleName, dto.getModuleName(), StrUtil.isNotBlank(dto.getModuleName()))
                .like(SysOperationLog::getOperationUserName, dto.getOperationUserName(), StrUtil.isNotBlank(dto.getOperationUserName()))
                .like(SysOperationLog::getIp, dto.getIp(), StrUtil.isNotBlank(dto.getIp()))
                .orderBy(SysOperationLog::getCreateTime, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysOperationLogOutDto.class);
        return new PageResult<>(sysOperationLogOutDtoPage);
    }
}




