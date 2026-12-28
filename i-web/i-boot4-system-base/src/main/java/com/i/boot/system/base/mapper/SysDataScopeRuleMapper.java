package com.i.boot.system.base.mapper;

import com.i.boot.system.base.domain.SysDataScopeRule;
import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author : hui
 * date : 2025/11/11 18:14
 * description :
 */
public interface SysDataScopeRuleMapper extends BaseMapper<SysDataScopeRule> {


    @Select("""
              <script>
              SELECT * from sys_data_scope_rule
                <where>
                      <if test='keys!=null and keys.length>0 '>
                         key in
                           <foreach collection="keys" index="index" item="item" open="(" separator="," close=")">
                            #{item,jdbcType=VARCHAR}
                           </foreach>
                       </if>
                   AND user_or_role_id = #{userOrRoleId, jdbcType=BIGINT}
                 </where>
              </script>
            """)
    public List<SysDataScopeRule> selectByKeysAndUserOrRoleId(@Param("keys") String[] keys, @Param("userOrRoleId") Long userOrRoleId);
}
