package org.demo.admin.enums.CustomTypeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.demo.admin.enums.BusinessLogFunctionModuleEnum;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(BusinessLogFunctionModuleEnum.class)
public class BusinessLogFunctionModuleTypeHandler extends BaseTypeHandler<BusinessLogFunctionModuleEnum> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BusinessLogFunctionModuleEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i,parameter.getCode());
    }

    @Override
    public BusinessLogFunctionModuleEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return codeOf(rs.getInt(columnName));
    }

    @Override
    public BusinessLogFunctionModuleEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return codeOf(rs.getInt(columnIndex));
    }

    @Override
    public BusinessLogFunctionModuleEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return codeOf(cs.getInt(columnIndex));
    }
    private BusinessLogFunctionModuleEnum codeOf(int code) {
        for (BusinessLogFunctionModuleEnum role : BusinessLogFunctionModuleEnum.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的 UserStatus code: " + code);
    }
}
