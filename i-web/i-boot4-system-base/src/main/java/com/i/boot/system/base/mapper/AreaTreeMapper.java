package com.i.boot.system.base.mapper;


import com.i.boot.system.base.domain.AreaTree;
import com.i.boot.system.base.dto.AreaTreeOutDto;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author hui
 * @description 针对表【area_tree】的数据库操作Mapper
 * @createDate 2024-04-24 11:15:37
 * @Entity com.i.boot.system.base.domain.AreaTree
 */
public interface AreaTreeMapper extends BaseMapper<AreaTree> {

    /**
     * 查询下级地区
     *
     * @param code 区域编码
     * @return
     */
    @Select("""
            WITH RECURSIVE region_tree AS (
                	SELECT
                		id,
                		p_code,
                		name,
                		code,
                		LEVEL,
                		1 AS level_tree,
                		CAST (name AS VARCHAR (1000)) AS path
                	FROM
                		area_tree
                	WHERE
                		code = #{code} UNION ALL
                	SELECT
                		r.id,
                		r.p_code,
                		r.name,
                		r.code,
                		r.LEVEL,
                		rt.level_tree + 1 AS level_tree,
                		CAST (rt.path || ' -> ' || r.name AS VARCHAR (1000)) AS path
                	FROM
                		area_tree r
                		INNER JOIN region_tree rt ON r.p_code = rt.code
                ) SELECT
                	id,
                p_code AS parent_code,
                name AS name,
                code AS code,
                LEVEL,
                level_tree AS level_tree,
                path AS path
                FROM
                	region_tree
                ORDER BY
                	level_tree,
                	code;
            """)
    public List<AreaTreeOutDto> queryAreaChildren(@Param("code") Integer code);

    /**
     * 查询上级地区
     *
     * @param code 区域编码
     * @return
     */
    @Select("""
            WITH RECURSIVE region_tree AS (
                                                    	SELECT
                                                    		id,
                                                    		p_code,
                                                    		name,
                                                    		code,
                                                    		LEVEL,
                                                    		1 AS level_tree,
                                                    		CAST (name AS VARCHAR (1000)) AS path
                                                    	FROM
                                                    		area_tree
                                                    	WHERE
                                                    		code = #{code} UNION ALL
                                                    	SELECT
                                                    		r.id,
                                                    		r.p_code,
                                                    		r.name,
                                                    		r.code,
                                                    		r.LEVEL,
                                                    		rt.level_tree + 1 AS level_tree,
                                                    		CAST (rt.path || ' -> ' || r.name AS VARCHAR (1000)) AS path
                                                    	FROM
                                                    		area_tree r
                                                    		INNER JOIN region_tree rt ON r.code = rt.p_code
                                                    ) SELECT
                                                    	id,
                                                    	p_code AS parent_code,
                                                    	name AS name,
                                                    	code AS code,
                                                    	LEVEL,
                                                    	level_tree AS level_tree,
                                                    	path AS path
                                                    FROM
                                                    	region_tree
                                                    ORDER BY
                                                    	level_tree,
                                                    	code;
            """)
    public List<AreaTreeOutDto> queryAreaParent(@Param("code") Integer code);
}




