package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.SysDicData;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.mybatisflex.core.service.IService;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_dic_data(数据字典表)】的数据库操作Service
 * @createDate 2024-03-30 23:27:57
 */
public interface SysDicDataService extends IService<SysDicData> {

    public Boolean addDicData(SysDicDataInDto dto);

    public Boolean delDicData(BaseValidIdIdDto dto);

    public List<SysDicTypeEnumOutDto> allDicType(SysDicDataStatusInDto dto);

    public SysDicTypeEnumOutDto oneDicType(SysDicDataPageDto dto);

    public List<SysDicDataOutDto> oneDicTypeList(SysDicDataTypeInDto dto);
}
