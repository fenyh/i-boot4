package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysParam;
import com.i.boot.system.base.dto.SysParamOutDto;
import com.i.boot.system.base.dto.SysParamPageDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

/**
 * @author huii
 * @description 针对表【sys_param(参数配置表)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysParamService extends IService<SysParam> {

    public PageResult<SysParamOutDto> page(SysParamPageDto dto);

    /**
     * 根据系统参数 key 获取系统参数
     *
     * @param paramKey
     * @return
     */
    public SysParamOutDto getByParamKey(String paramKey);
}
