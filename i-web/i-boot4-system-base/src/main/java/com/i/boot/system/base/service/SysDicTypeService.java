package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysDicType;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;

/**
 * @author huii
 * @description 针对表【sys_dic_type(字典类型)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysDicTypeService extends IService<SysDicType> {

    public Boolean addDicType(SysDicTypeInDto dto);

    public Boolean updateDicType(SysDicTypeInDto dto);

    public Boolean delDicType(BaseValidIdIdDto dto);

    public PageResult<SysDicTypeOutDto> pageDicType(SysDicTypePageDto dto);

}
