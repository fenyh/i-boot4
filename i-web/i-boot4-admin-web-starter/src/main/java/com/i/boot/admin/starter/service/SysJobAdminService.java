package com.i.boot.admin.starter.service;

import com.i.boot.admin.starter.dto.SysJobOutDto;
import com.i.boot.admin.starter.dto.SysJobQueryDto;
import com.i.boot.admin.starter.dto.SysJobRecordOutDto;
import com.i.boot.web.core.dto.PageResult;

/**
 * @author : hui
 * @date : Created in 2024/8/15 上午10:25
 * @description :
 */
public interface SysJobAdminService {


    public PageResult<SysJobOutDto> page(SysJobQueryDto dto);

    public PageResult<SysJobRecordOutDto> recordPage(SysJobQueryDto dto);
}
