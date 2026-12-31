package org.demo.admin.enums.CustomTypeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.demo.admin.enums.UserRolesEnum;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(UserRolesEnum.class)   // 声明这个处理器负责 AccountRole 类型
public class UserRoleTypeHandler extends BaseTypeHandler<UserRolesEnum> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, UserRolesEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i,parameter.getCode());
    }

    @Override
    public UserRolesEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return codeOf(rs.getInt(columnName));
    }

    @Override
    public UserRolesEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return codeOf(rs.getInt(columnIndex));
    }

    @Override
    public UserRolesEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return codeOf(cs.getInt(columnIndex));
    }
    private UserRolesEnum codeOf(int code) {
        for (UserRolesEnum role : UserRolesEnum.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的 UserStatus code: " + code);
    }
}
