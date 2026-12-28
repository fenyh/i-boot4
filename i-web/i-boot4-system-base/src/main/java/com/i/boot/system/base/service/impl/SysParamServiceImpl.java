package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.system.base.domain.SysParam;
import com.i.boot.system.base.dto.SysParamOutDto;
import com.i.boot.system.base.dto.SysParamPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysParamMapper;
import com.i.boot.system.base.service.SysParamService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author huii
 * @description 针对表【sys_param(参数配置表)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysParamServiceImpl extends ServiceImpl<SysParamMapper, SysParam>
        implements SysParamService {

    @Override
    public PageResult<SysParamOutDto> page(SysParamPageDto dto) {
        Page<SysParamOutDto> sysParamOutDtoPage = this.queryChain()
                .from(SysParam.class).like(SysParam::getParamName, dto.getParamName(), StrUtil.isNotBlank(dto.getParamName()))
                .like(SysParam::getParamKey, dto.getParamKey(), StrUtil.isNotBlank(dto.getParamKey()))
                .orderBy(SysParam::getCreateTime, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysParamOutDto.class);
        return new PageResult<>(sysParamOutDtoPage);
    }

    @Override
    public SysParamOutDto getByParamKey(String paramKey) {

        return this.queryChain()
                .eq(SysParam::getParamKey, paramKey)
                .oneAs(SysParamOutDto.class);
    }
}




