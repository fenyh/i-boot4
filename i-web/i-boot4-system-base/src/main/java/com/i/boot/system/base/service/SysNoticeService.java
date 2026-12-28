package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysNotice;
import com.i.boot.system.base.dto.SysNoticeOutDto;
import com.i.boot.system.base.dto.SysNoticePageDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

/**
 * @author huii
 * @description 针对表【sys_notice(系统公告表)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysNoticeService extends IService<SysNotice> {


    public PageResult<SysNoticeOutDto> pageNotice(SysNoticePageDto dto);

}
