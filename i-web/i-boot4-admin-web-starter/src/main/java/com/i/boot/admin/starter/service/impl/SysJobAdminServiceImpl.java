package com.i.boot.admin.starter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.admin.starter.dto.SysJobOutDto;
import com.i.boot.admin.starter.dto.SysJobQueryDto;
import com.i.boot.admin.starter.dto.SysJobRecordOutDto;
import com.i.boot.admin.starter.service.SysJobAdminService;
import com.i.boot.system.base.domain.SysJob;
import com.i.boot.system.base.domain.SysJobRecord;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryChain;
import org.springframework.stereotype.Service;

/**
 * @author : hui
 * @date : Created in 2024/8/15 上午10:25
 * @description :
 */
@Service
public class SysJobAdminServiceImpl implements SysJobAdminService {
    @Override
    public PageResult<SysJobOutDto> page(SysJobQueryDto dto) {
        Page<SysJobOutDto> sysJobOutDtoPage = QueryChain.of(SysJob.class)
                .from(SysJob.class)
                .eq(SysJob::getJobName, dto.getJobName(), StrUtil.isNotEmpty(dto.getJobName()))
                .eq(SysJob::getJobStatus, dto.getJobStatus(), StrUtil.isNotEmpty(dto.getJobStatus()))
                .orderBy(SysJob::getId, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysJobOutDto.class);
        return new PageResult<>(sysJobOutDtoPage);
    }

    @Override
    public PageResult<SysJobRecordOutDto> recordPage(SysJobQueryDto dto) {
        Page<SysJobRecordOutDto> sysJobOutDtoPage = QueryChain.of(SysJobRecord.class)
                .from(SysJobRecord.class)
                .eq(SysJobRecord::getJobName, dto.getJobName(), StrUtil.isNotEmpty(dto.getJobName()))
                .eq(SysJobRecord::getJobStatus, dto.getJobStatus(), StrUtil.isNotEmpty(dto.getJobStatus()))
                .orderBy(SysJobRecord::getId, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysJobRecordOutDto.class);
        return new PageResult<>(sysJobOutDtoPage);
    }
}
