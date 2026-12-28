package com.i.boot.system.base.service.impl;

import cn.hutool.core.util.StrUtil;
import com.i.boot.utils.exception.SystemBaseException;
import com.i.boot.utils.valided.CheckUtil;
import com.i.boot.web.core.constant.IsSystemEnum;
import com.i.boot.system.base.domain.SysDicData;
import com.i.boot.system.base.domain.SysDicType;
import com.i.boot.system.base.dto.*;
import com.i.boot.web.core.dto.BaseValidIdIdDto;
import com.i.boot.web.core.dto.PageResult;
import com.i.boot.system.base.mapper.SysDicTypeMapper;
import com.i.boot.system.base.service.SysDicTypeService;
import com.i.boot.web.core.utils.BeanUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.update.UpdateChain;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * @author huii
 * @description 针对表【sys_dic_type(字典类型)】的数据库操作Service实现
 * @createDate 2024-03-30 23:27:57
 */
@Service
public class SysDicTypeServiceImpl extends ServiceImpl<SysDicTypeMapper, SysDicType>
        implements SysDicTypeService {

    @Override
    public Boolean addDicType(SysDicTypeInDto dto) {
        boolean existed = this.queryChain()
                .from(SysDicType.class).eq(SysDicType::getCode, dto.getCode())
                .exists();
        CheckUtil.isTrueThrow(existed).throwMessage("字段code已存在");
        SysDicType bean = BeanUtils.toBean(dto, SysDicType.class);
        return this.save(bean);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean updateDicType(SysDicTypeInDto dto) {
        SysDicType sysDicType2 = this.getById(dto.getId());
        CheckUtil.isNullThrow(sysDicType2).throwMessage("字典不存在");

        boolean existed = this.queryChain()
                .from(SysDicType.class).eq(SysDicType::getCode, dto.getCode())
                .ne(SysDicType::getId, dto.getId())
                .exists();
        CheckUtil.isTrueThrow(existed).throwMessage("字段code已存在");
        SysDicType bean = BeanUtils.toBean(dto, SysDicType.class);

        //同步修改dicData 中的code
        UpdateChain.of(SysDicData.class)
                .from(SysDicData.class)
                .set(SysDicData::getDicTypeCode, dto.getCode())
                .eq(SysDicData::getDicTypeCode, sysDicType2.getCode()).update();

        return this.updateById(bean);
    }

    @Override
    public Boolean delDicType(BaseValidIdIdDto dto) {
        SysDicType sysDicType = this.getById(dto.getId());
        if (Objects.isNull(sysDicType)) {
            throw new SystemBaseException("数据字典类型不存在");
        }
        if (Objects.equals(IsSystemEnum.SYSTEM_YES.getCode(), sysDicType.getIsSystem())) {
            throw new SystemBaseException("系统内置不允许删除");
        }
        return this.removeById(dto.getId());
    }

    @Override
    public PageResult<SysDicTypeOutDto> pageDicType(SysDicTypePageDto dto) {

        Page<SysDicTypeOutDto> sysDicTypeOutDtoPage = this.queryChain().like(SysDicType::getDicName, dto.getDicName(), StrUtil.isNotBlank(dto.getDicName()))
                .from(SysDicType.class)
                .like(SysDicType::getCode, dto.getCode(), StrUtil.isNotBlank(dto.getCode()))
                .eq(SysDicType::getDicStatus, dto.getDicStatus(), StrUtil.isNotBlank(dto.getDicStatus()))
                .eq(SysDicType::getIsSystem, dto.getIsSystem(), StrUtil.isNotBlank(dto.getIsSystem()))
                .orderBy(SysDicType::getId, false)
                .pageAs(new Page<>(dto.getPageIndex(), dto.getPageSize()), SysDicTypeOutDto.class);
        return new PageResult<>(sysDicTypeOutDtoPage);
    }
}




