package org.demo.admin.enums.CustomTypeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.demo.admin.enums.BusinessLogOperationResultEnum;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(BusinessLogOperationResultEnum.class)
public class BusinessLogOperationResultTypeHandler extends BaseTypeHandler<BusinessLogOperationResultEnum> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BusinessLogOperationResultEnum parameter, JdbcType jdbcType) throws SQLException {
        ps.setInt(i,parameter.getCode());
    }

    @Override
    public BusinessLogOperationResultEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return codeOf(rs.getInt(columnName));
    }

    @Override
    public BusinessLogOperationResultEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return codeOf(rs.getInt(columnIndex));
    }

    @Override
    public BusinessLogOperationResultEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return codeOf(cs.getInt(columnIndex));
    }
    private BusinessLogOperationResultEnum codeOf(int code) {
        for (BusinessLogOperationResultEnum role : BusinessLogOperationResultEnum.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("未知的 UserStatus code: " + code);
    }
}
