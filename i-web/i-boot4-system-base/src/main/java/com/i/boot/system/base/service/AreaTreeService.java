package com.i.boot.system.base.service;

import com.i.boot.system.base.domain.AreaTree;
import com.i.boot.system.base.dto.AreaTreeAddDto;
import com.i.boot.system.base.dto.AreaTreeOutDto;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * @author hui
 * @description 针对表【area_tree】的数据库操作Service
 * @createDate 2024-04-24 11:15:37
 */
public interface AreaTreeService extends IService<AreaTree> {

    public List<AreaTreeAddDto> selectAreaTreeForParentCode(Long code);


    /**
     * 查询子省市区
     *
     * @param code
     * @return
     */
    public List<AreaTreeOutDto> queryAreaChild(Integer code);

    /**
     * 查询父省市区
     *
     * @param code
     * @return
     */
    public List<AreaTreeOutDto> queryAreaParent(Integer code);

}
