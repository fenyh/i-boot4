package com.i.boot.system.base.service.impl;


import com.i.boot.system.base.domain.AreaTree;
import com.i.boot.system.base.domain.table.AreaTreeTableDef;
import com.i.boot.system.base.dto.AreaTreeAddDto;
import com.i.boot.system.base.dto.AreaTreeOutDto;
import com.i.boot.system.base.mapper.AreaTreeMapper;
import com.i.boot.system.base.service.AreaTreeService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author hui
 * @description 针对表【area_tree】的数据库操作Service实现
 * @createDate 2024-04-24 11:15:37
 */
@Service
public class AreaTreeServiceImpl extends ServiceImpl<AreaTreeMapper, AreaTree>
        implements AreaTreeService {

    @Override
    public List<AreaTreeAddDto> selectAreaTreeForParentCode(Long code) {
        if (Objects.isNull(code)) {
            code = 0L;
        }
        return this.listAs(
                QueryWrapper.create()
                        .select(AreaTreeTableDef.AREA_TREE.ALL_COLUMNS)
                        .from(AreaTree.class)
                        .where(AreaTreeTableDef.AREA_TREE.PARENT_CODE.eq(code))
                , AreaTreeAddDto.class);
    }

    @Override
    public List<AreaTreeOutDto> queryAreaChild(Integer code) {
        return this.mapper.queryAreaChildren(code);
    }

    @Override
    public List<AreaTreeOutDto> queryAreaParent(Integer code) {
        return this.mapper.queryAreaParent(code);
    }
}




