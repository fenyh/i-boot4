package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysPost;
import com.i.boot.system.base.dto.SysPostOutDto;
import com.i.boot.system.base.dto.SysPostPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_post(岗位信息表)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysPostService extends IService<SysPost> {
    public List<SysPostOutDto> listPost();

    public PageResult<SysPostOutDto> pagePost(SysPostPageDto dto);
}
