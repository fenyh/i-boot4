package com.i.boot.web.core.service.impl;

import com.i.boot.web.core.domain.SysFileDetail;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.web.core.dto.SysFileOutDto;
import com.i.boot.web.core.dto.SysFilePageDto;
import com.i.boot.web.core.mapper.SysFileDetailMapper;
import com.i.boot.web.core.service.SysFileDetailService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @author huii
 * @description 针对表【sys_file_detail(统一文件)】的数据库操作Service实现
 * @createDate 2024-04-23 11:31:11
 */
@Service
public class SysFileDetailServiceImpl extends ServiceImpl<SysFileDetailMapper, SysFileDetail>
        implements SysFileDetailService {

    @Override
    public PageResult<SysFileOutDto> pageFiles(SysFilePageDto dto) {
        Page<SysFileOutDto> page = this.queryChain()
                .from(SysFileDetail.class)
                .like(SysFileDetail::getOriginalFilename, dto.getOriginalFilename(),
                        StringUtils.hasText(dto.getOriginalFilename()))
                .orderBy(SysFileDetail::getCreateTime, false)
                .orderBy(SysFileDetail::getId, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysFileOutDto.class);
        return new PageResult<>(page);
    }
}




