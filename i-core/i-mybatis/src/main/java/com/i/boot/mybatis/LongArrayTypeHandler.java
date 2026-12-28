package com.i.boot.mybatis;


import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : hui
 * date : 2025/11/11 14:29
 * description :
 */


public class LongArrayTypeHandler extends BaseTypeHandler<List<Long>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Long> parameter, JdbcType jdbcType) throws SQLException {
        // 因为您的path是只读的计算字段，此方法可能用不到，但需要实现
        Array array = ps.getConnection().createArrayOf("int8", parameter.toArray());
        ps.setArray(i, array);
    }

    @Override
    public List<Long> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return arrayToList(rs.getArray(columnName));
    }

    @Override
    public List<Long> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return arrayToList(rs.getArray(columnIndex));
    }

    @Override
    public List<Long> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return arrayToList(cs.getArray(columnIndex));
    }

    private List<Long> arrayToList(Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return null;
        }
        Object array = sqlArray.getArray();
        if (array instanceof Long[]) {
            return Arrays.asList((Long[]) array);
        } else if (array instanceof Object[]) {
            // 处理可能返回的Integer[]等情况，统一转为Long
            return Arrays.stream((Object[]) array)
                    .map(obj -> ((Number) obj).longValue())
                    .collect(Collectors.toList());
        }
        return null;
    }
}
