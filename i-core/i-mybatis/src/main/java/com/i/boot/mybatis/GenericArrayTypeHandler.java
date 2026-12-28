package com.i.boot.mybatis;


import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author : hui
 * date : 2025/11/11 14:52
 * description :
 */
public class GenericArrayTypeHandler extends BaseTypeHandler<List<Object>> {
    // 定义PostgreSQL数组类型与Java类型的映射
    private static final String TYPE_NAME_VARCHAR = "varchar";
    private static final String TYPE_NAME_INTEGER = "integer";
    private static final String TYPE_NAME_BIGINT = "bigint";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Object> parameter, JdbcType jdbcType) throws SQLException {
        String typeName = null;
        if (parameter.isEmpty()) {
            // 如果列表为空，可以设置为一个空的特定类型数组，这里以varchar为例
            typeName = TYPE_NAME_VARCHAR;
        } else {
            // 根据列表第一个元素的类型决定数组类型
            Object firstElement = parameter.get(0);
            if (firstElement instanceof String) {
                typeName = TYPE_NAME_VARCHAR;
            } else if (firstElement instanceof Integer) {
                typeName = TYPE_NAME_INTEGER;
            } else if (firstElement instanceof Long) {
                typeName = TYPE_NAME_BIGINT;
            }
        }

        if (typeName == null) {
            throw new TypeException("ArrayTypeHandler parameter typeName error, parameter: " + parameter);
        }

        // 创建PostgreSQL数组并设置参数
        Connection conn = ps.getConnection();
        Array array = conn.createArrayOf(typeName, parameter.toArray());
        ps.setArray(i, array);
    }

    @Override
    public List<Object> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return getArrayAsList(rs.getArray(columnName));
    }

    @Override
    public List<Object> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return getArrayAsList(rs.getArray(columnIndex));
    }

    @Override
    public List<Object> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return getArrayAsList(cs.getArray(columnIndex));
    }

    private List<Object> getArrayAsList(Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return null;
        }
        // 将SQL数组转换为Object数组，然后转换为List
        Object[] array = (Object[]) sqlArray.getArray();
        List<Object> result = new ArrayList<>();
        for (Object element : array) {
            result.add(element);
        }
        return result;
    }
}
