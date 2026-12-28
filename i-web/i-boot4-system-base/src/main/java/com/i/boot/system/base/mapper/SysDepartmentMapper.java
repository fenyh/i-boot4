package com.i.boot.system.base.mapper;

import com.i.boot.mybatis.LongArrayTypeHandler;
import com.i.boot.system.base.domain.SysDepartment;
import com.i.boot.system.base.dto.SysDepartmentTreeDto;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author huii
 * @description 针对表【sys_department(部门信息表)】的数据库操作Mapper
 * @createDate 2024-03-30 23:27:57
 * @Entity com.i.boot.system.base.domain.SysDepartment
 */
public interface SysDepartmentMapper extends BaseMapper<SysDepartment> {

    /**
     * 查询部门子部门
     *
     * @param id
     * @return
     */
    @Select("""
            WITH RECURSIVE department_tree AS (
                SELECT id, p_id, dic_status ,remark,department_name,first_sort,department_head_name,department_head_phone,department_head_mail,create_time,update_time , 1 AS level, ARRAY[id] AS path
                FROM sys_department WHERE id = #{id} AND dic_status = '1'
                UNION ALL
                SELECT d.id, d.p_id, d.dic_status ,d.remark,d.department_name,d.first_sort,d.department_head_name,d.department_head_phone,d.department_head_mail,d.create_time,d.update_time ,  dt.level + 1, dt.path || d.id
                FROM sys_department d
                INNER JOIN department_tree dt ON d.p_id = dt.id
                WHERE d.id != ALL(dt.path) AND d.dic_status = '1'
            )
            SELECT id, p_id, dic_status ,remark,department_name,first_sort,department_head_name,department_head_phone,department_head_mail, create_time,update_time,
                   level,
                   path::bigint[] AS path
            FROM department_tree
            ORDER BY level , first_sort;
            """)
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "p_id", property = "pId"),
            @Result(column = "remark", property = "remark"),
            @Result(column = "department_name", property = "departmentName"),
            @Result(column = "first_sort", property = "firstSort"),
            @Result(column = "department_head_name", property = "departmentHeadName"),
            @Result(column = "department_head_phone", property = "departmentHeadPhone"),
            @Result(column = "department_head_mail", property = "departmentHeadMail"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime"),
            @Result(column = "level", property = "level"),
            @Result(column = "path", property = "path", typeHandler = LongArrayTypeHandler.class)
    })
    public List<SysDepartmentTreeDto> queryDepartmentChildren(@Param("id") Long id);

    /**
     * 查询部门父部门
     *
     * @param id
     * @return
     */
    @Select("""
            WITH RECURSIVE parent_departments AS (
                SELECT id, p_id, dic_status ,remark,department_name,first_sort,department_head_name,department_head_phone,department_head_mail,create_time,update_time , 1 AS level, ARRAY[id] AS path
                FROM sys_department WHERE id = #{id} AND dic_status = '1'
                UNION ALL
                SELECT d.id, d.p_id, d.dic_status ,d.remark,d.department_name,d.first_sort,d.department_head_name,d.department_head_phone,d.department_head_mail,d.create_time,d.update_time ,  dt.level + 1, dt.path || d.id
                FROM sys_department d
                INNER JOIN parent_departments dt ON d.id = dt.p_id
                WHERE d.id != ALL(dt.path) AND d.dic_status = '1'
            )
            SELECT id, p_id, dic_status ,remark,department_name,first_sort,department_head_name,department_head_phone,department_head_mail, create_time,update_time,
                   level,
                   path::bigint[] AS path
            FROM parent_departments
            ORDER BY level , first_sort;
            """)
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "p_id", property = "pId"),
            @Result(column = "remark", property = "remark"),
            @Result(column = "department_name", property = "departmentName"),
            @Result(column = "first_sort", property = "firstSort"),
            @Result(column = "department_head_name", property = "departmentHeadName"),
            @Result(column = "department_head_phone", property = "departmentHeadPhone"),
            @Result(column = "department_head_mail", property = "departmentHeadMail"),
            @Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime"),
            @Result(column = "level", property = "level"),
            @Result(column = "path", property = "path", typeHandler = LongArrayTypeHandler.class)
    })
    public List<SysDepartmentTreeDto> queryDepartmentParent(@Param("id") Long id);
}




