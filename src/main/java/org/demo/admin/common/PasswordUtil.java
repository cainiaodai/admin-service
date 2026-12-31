package org.demo.admin.common;

import org.mindrot.jbcrypt.BCrypt;

/**
 * 这是一个静态工具类，用于对用户密码做 HASH 处理。</br>
 * 默认情况下，采用 COST = 12</br>
 */
public final class PasswordUtil {

    private static final int COST = 12;  // 全系统统一的工作因子

    /** 注册/改密时调用：明文 -> 哈希串（存数据库的就是它） */
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(COST));
    }

    /** 登录时调用：明文 vs 库里的哈希 */
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException e) {
            // 库里数据不是合法 BCrypt 格式（比如历史遗留明文），视为校验失败
            return false;
        }
    }

    private PasswordUtil() {}
}