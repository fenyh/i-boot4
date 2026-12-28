package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.system.base.domain.SysNotice;
import com.i.boot.system.base.dto.SysNoticeOutDto;
import com.i.boot.system.base.dto.SysNoticePageDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysNoticeMapper;
import com.i.boot.system.base.service.SysNoticeService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author huii
 * @description 针对表【sys_notice(系统公告表)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysNoticeServiceImpl extends ServiceImpl<SysNoticeMapper, SysNotice>
        implements SysNoticeService {

    @Override
    public PageResult<SysNoticeOutDto> pageNotice(SysNoticePageDto dto) {
        Page<SysNoticeOutDto> sysNoticeOutDtoPage = this.queryChain()
                .from(SysNotice.class).like(SysNotice::getTitle, dto.getTitle(), StrUtil.isNotBlank(dto.getTitle()))
                .eq(SysNotice::getDicNotice, dto.getDicNotice(), StrUtil.isNotBlank(dto.getDicNotice()))
                .orderBy(SysNotice::getCreateTime, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysNoticeOutDto.class);
        return new PageResult<>(sysNoticeOutDtoPage);
    }
}




