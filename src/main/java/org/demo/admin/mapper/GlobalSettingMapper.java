package org.demo.admin.mapper;

import org.demo.admin.dto.GlobalSettingDTO;
import org.demo.admin.entity.GlobalSetting;

public interface GlobalSettingMapper {
    /**
     * 查询全局策略
     */
    GlobalSetting queryGlobalSetting();

    /**
     * 更新全局策略
     */
    void updateGlobalSetting(GlobalSettingDTO globalSetting);

    /**
     * 查询密码策略
     */
    String queryPasswordPolicy();
}
