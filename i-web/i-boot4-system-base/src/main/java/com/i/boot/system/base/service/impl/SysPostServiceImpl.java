package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.web.core.constant.StatusEnum;
import com.i.boot.system.base.domain.SysPost;
import com.i.boot.system.base.dto.SysPostOutDto;
import com.i.boot.system.base.dto.SysPostPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysPostMapper;
import com.i.boot.system.base.service.SysPostService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_post(岗位信息表)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysPostServiceImpl extends ServiceImpl<SysPostMapper, SysPost>
        implements SysPostService {

    @Override
    public List<SysPostOutDto> listPost() {
        return this.queryChain().eq(SysPost::getDicStatus, StatusEnum.AVAILABLE.getCode())
                .orderBy(SysPost::getFirstSort, false)
                .listAs(SysPostOutDto.class);
    }

    @Override
    public PageResult<SysPostOutDto> pagePost(SysPostPageDto dto) {
        Page<SysPostOutDto> sysPostOutDtoPage = this.queryChain()
                .from(SysPost.class)
                .eq(SysPost::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .like(SysPost::getPostName, dto.getPostName(), StrUtil.isNotBlank(dto.getPostName()))
                .like(SysPost::getCode, dto.getCode(), StrUtil.isNotBlank(dto.getCode()))
                .orderBy(SysPost::getFirstSort, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysPostOutDto.class);
        return new PageResult<>(sysPostOutDtoPage);
    }
}




