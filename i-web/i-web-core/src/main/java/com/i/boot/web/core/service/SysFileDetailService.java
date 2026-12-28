package com.i.boot.web.core.service;

import com.i.boot.web.core.domain.SysFileDetail;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.dto.SysFileOutDto;
import com.i.boot.web.core.dto.SysFilePageDto;
import com.mybatisflex.core.service.IService;


/**
 * @author huii
 * @description 针对表【sys_file_detail(统一文件)】的数据库操作Service
 * @createDate 2024-04-23 11:31:11
 */
public interface SysFileDetailService extends IService<SysFileDetail> {

    PageResult<SysFileOutDto> pageFiles(SysFilePageDto dto);

}
