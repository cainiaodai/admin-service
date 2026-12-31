package org.demo.admin.enums.CustomTypeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.demo.admin.enums.BusinessLogResourceTypeEnum;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(BusinessLogResourceTypeEnum.class)
public class BusinessLogResourceTypeHandler extends BaseTypeHandler<BusinessLogResourceTypeEnum> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BusinessLogResourceTypeEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i,parameter.getCode());
    }

    @Override
    public BusinessLogResourceTypeEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return codeOf(rs.getInt(columnName));
    }

    @Override
    public BusinessLogResourceTypeEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return codeOf(rs.getInt(columnIndex));
    }

    @Override
    public BusinessLogResourceTypeEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return codeOf(cs.getInt(columnIndex));
    }
    private BusinessLogResourceTypeEnum codeOf(int code) {
        for (BusinessLogResourceTypeEnum role : BusinessLogResourceTypeEnum.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的 UserStatus code: " + code);
    }
}
