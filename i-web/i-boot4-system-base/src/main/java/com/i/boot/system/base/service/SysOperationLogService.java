package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysOperationLog;
import com.i.boot.system.base.dto.SysOperationLogOutDto;
import com.i.boot.system.base.dto.SysOperationLogPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

/**
 * @author huii
 * @description 针对表【sys_operation_log(操作日志)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysOperationLogService extends IService<SysOperationLog> {
    public PageResult<SysOperationLogOutDto> pageOperationLog(SysOperationLogPageDto dto);
}
