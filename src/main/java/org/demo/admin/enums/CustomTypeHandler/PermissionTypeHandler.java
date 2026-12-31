package org.demo.admin.enums.CustomTypeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.demo.admin.enums.PermissionTypeEnum;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(PermissionTypeEnum.class)// 声明这个处理器负责 Language.class 类型
public class PermissionTypeHandler extends BaseTypeHandler<PermissionTypeEnum> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, PermissionTypeEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i,parameter.getCode());
    }

    @Override
    public PermissionTypeEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return codeOf(rs.getInt(columnName));
    }

    @Override
    public PermissionTypeEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return codeOf(rs.getInt(columnIndex));
    }

    @Override
    public PermissionTypeEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return codeOf(cs.getInt(columnIndex));
    }
    private PermissionTypeEnum codeOf(int code) {
        for (PermissionTypeEnum role : PermissionTypeEnum.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的 PermissionType code: " + code);
    }
}