package com.i.boot.system.base.service.impl;


import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.web.core.constant.IsSystemEnum;
import com.i.boot.system.base.domain.SysDicData;
import com.i.boot.system.base.domain.SysDicType;
import com.i.boot.system.base.domain.table.SysDicDataTableDef;
import com.i.boot.system.base.domain.table.SysDicTypeTableDef;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysDicDataMapper;
import com.i.boot.system.base.service.SysDicDataService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.query.QueryChain;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author huii
 * @description 针对表【sys_dic_data(数据字典表)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysDicDataServiceImpl extends ServiceImpl<SysDicDataMapper, SysDicData>
        implements SysDicDataService {

    @Override
    public Boolean addDicData(SysDicDataInDto dto) {
        return this.save(BeanUtils.toBean(dto, SysDicData.class));
    }

    @Override
    public Boolean delDicData(BaseValidIdIdDto dto) {
        SysDicData sysDicData = this.getById(dto.getId());
        if (Objects.isNull(sysDicData)) {
            throw new SystemBaseException("数据字典不存在");
        }
        SysDicType sysDicType = QueryChain.of(SysDicType.class)
                .from(SysDicType.class)
                .eq(SysDicType::getCode, sysDicData.getDicTypeCode()).one();
        if (Objects.isNull(sysDicType)) {
            throw new SystemBaseException("数据字典类型不存在");
        }
        if (Objects.equals(IsSystemEnum.SYSTEM_YES.getCode(), sysDicType.getIsSystem())) {
            throw new SystemBaseException("数据字典系统内置，不允许删除");
        }
        return this.removeById(dto.getId());
    }

    @Override
    public List<SysDicTypeEnumOutDto> allDicType(SysDicDataStatusInDto dto) {

        return this.queryChain().eq(SysDicType::getDicStatus, dto.getDicStatus(), StrUtil.isNotEmpty(dto.getDicStatus()))
                .listAs(SysDicTypeEnumOutDto.class);
        //return this.mapper.allDicType(dto);
    }

    @Override
    public SysDicTypeEnumOutDto oneDicType(SysDicDataPageDto dto) {
        //关联查询
        QueryWrapper queryWrapper = QueryWrapper.create().select(
                        SysDicTypeTableDef.SYS_DIC_TYPE.ID,
                        SysDicTypeTableDef.SYS_DIC_TYPE.CODE,
                        SysDicTypeTableDef.SYS_DIC_TYPE.DIC_NAME.as("name"),
                        SysDicTypeTableDef.SYS_DIC_TYPE.IS_SYSTEM,
                        SysDicTypeTableDef.SYS_DIC_TYPE.DIC_STATUS,

                        SysDicDataTableDef.SYS_DIC_DATA.ID.as("sysDicDataId"),
                        SysDicDataTableDef.SYS_DIC_DATA.DIC_TYPE_CODE,
                        SysDicDataTableDef.SYS_DIC_DATA.DIC_NAME,
                        SysDicDataTableDef.SYS_DIC_DATA.DIC_VALUE,
                        SysDicDataTableDef.SYS_DIC_DATA.REMARK,
                        SysDicDataTableDef.SYS_DIC_DATA.DIC_STATUS.as("dicStatusId"),
                        SysDicDataTableDef.SYS_DIC_DATA.FIRST_SORT
                ).from(SysDicType.class)
                .leftJoin(SysDicData.class)
                .on(SysDicTypeTableDef.SYS_DIC_TYPE.CODE.eq(SysDicDataTableDef.SYS_DIC_DATA.DIC_TYPE_CODE))
                .where(SysDicTypeTableDef.SYS_DIC_TYPE.DIC_STATUS.eq("1"))
                .eq(SysDicType::getDicStatus, dto.getDicStatus(), StrUtil.isNotEmpty(dto.getDicStatus()))
                .eq(SysDicType::getDicName, dto.getDicName(), StrUtil.isNotEmpty(dto.getDicName()))
                .eq(SysDicType::getCode, dto.getDicTypeCode(), StrUtil.isNotEmpty(dto.getDicTypeCode()))
                .eq(SysDicData::getDicTypeCode, dto.getDicTypeCode(), StrUtil.isNotEmpty(dto.getDicTypeCode()));


        return this.getMapper().selectOneByQueryAs(queryWrapper, SysDicTypeEnumOutDto.class);
    }

    @Override
    public List<SysDicDataOutDto> oneDicTypeList(SysDicDataTypeInDto dto) {
        return this.queryChain().eq(SysDicData::getDicTypeCode, dto.getDicTypeCode())
                .listAs(SysDicDataOutDto.class);
    }
}



