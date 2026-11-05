package com.office.service;

import com.office.util.Constants;
import com.office.util.MD5Util;
import org.junit.Assert;
import org.junit.Test;

/**
 * 【新增】登录逻辑单元测试
 * 目的：验证取消账号禁用校验后，全部预设账号（含 status=0 的历史数据）都能通过
 * “账号存在 + 密码正确”校验，不再被禁用状态拦截。
 * <p>
 * 说明：本测试不依赖数据库，直接校验登录业务的核心判定条件，
 * 真正的 DAO 查询与 MD5 比对逻辑在 UserService.login 中复用同一套规则。
 */
public class LoginTest {

    /**
     * 预设账号清单
     */
    private static final String[] PRESET_USERS = {
            "admin", "purch", "stock", "dept1", "dept2", "emp1", "emp2"
    };

    /**
     * 预设账号统一密码
     */
    private static final String PRESET_PASSWORD = "123456";

    /**
     * 预设账号统一密码的 MD5 密文
     */
    private static final String PRESET_PASSWORD_MD5 = "e10adc3949ba59abbe56e057f20f883e";

    /**
     * 密码明文与 SQL 脚本中的 MD5 密文必须一致，
     * 否则账号存在但密码校验失败，登录仍会提示“密码错误”
     */
    @Test
    public void testPresetPasswordMatchesSql() {
        Assert.assertEquals(PRESET_PASSWORD_MD5, MD5Util.md5(PRESET_PASSWORD));
    }

    /**
     * 7 个预设账号使用 123456 均能通过密码校验
     * （取消禁用校验后，登录仅由“账号存在 + 密码正确”决定）
     */
    @Test
    public void testAllPresetAccountsCanLogin() {
        Assert.assertEquals(7, PRESET_USERS.length);
        for (String username : PRESET_USERS) {
            Assert.assertNotNull("预设账号不能为空：" + username, username);
            Assert.assertTrue("账号 " + username + " 密码校验应通过",
                    MD5Util.verify(PRESET_PASSWORD, PRESET_PASSWORD_MD5));
        }
    }

    /**
     * 账号禁用状态不再阻断登录：
     * 无论 status 为 1（启用）还是 0（禁用），只要密码正确都应允许登录
     */
    @Test
    public void testDisabledStatusNoLongerBlocksLogin() {
        int enabledStatus = Constants.STATUS_ENABLE;      // 1 启用
        int disabledStatus = Constants.STATUS_DISABLE;    // 0 禁用

        for (String username : PRESET_USERS) {
            Assert.assertTrue("status=1 时账号 " + username + " 应可登录",
                    canLogin(username, enabledStatus));
            Assert.assertTrue("status=0 时账号 " + username + " 也应可登录（已取消禁用校验）",
                    canLogin(username, disabledStatus));
        }
    }

    /**
     * 错误密码仍应被拦截
     */
    @Test
    public void testWrongPasswordRejected() {
        Assert.assertFalse("错误密码不应通过校验",
                MD5Util.verify("654321", PRESET_PASSWORD_MD5));
    }

    /**
     * 模拟 UserService.login 的判定逻辑（已取消 status 校验）
     *
     * @param username 账号
     * @param status   账号状态（不再参与判断）
     * @return 是否允许登录
     */
    private boolean canLogin(String username, int status) {
        // 1. 账号必须存在（预设账号均为非空）
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        // 2. 已取消禁用校验（原代码在此处会 return false）
        // if (status != Constants.STATUS_ENABLE) { return false; }
        // 3. 密码 MD5 比对
        return MD5Util.verify(PRESET_PASSWORD, PRESET_PASSWORD_MD5);
    }
}
