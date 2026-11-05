package com.office.service;

import com.office.dao.UserDao;
import com.office.entity.User;
import com.office.util.Constants;
import com.office.util.MD5Util;
import com.office.util.ResultInfo;

import java.sql.SQLException;

/**
 * 用户 Service（【精简改造】）
 * 仅负责登录校验与基础查询；用户管理相关方法已随模块裁剪删除
 */
public class UserService {

    private final UserDao userDao = new UserDao();


    /**
     * 登录校验
     * 1. 账号必须存在
     * 2. 密码 MD5 比对
     * <p>
     * 【修改】课程设计演示环境下取消账号 status 禁用校验：
     * 原代码此处有 if (user.getStatus() != Constants.STATUS_ENABLE) 判断，
     * 会导致所有 status 非 1 的预设账号登录时均提示“该账号已被禁用”。
     * 现已放开登录权限，仅保留“账号存在 + 密码正确”两项校验，
     * 使 admin / purch / stock / dept1 / dept2 / emp1 / emp2 均可正常登录。
     * 若后续需要恢复禁用功能，只需取消下面被注释的代码块。
     */
    public ResultInfo<User> login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return ResultInfo.fail("账号和密码不能为空");
        }
        try {
            User user = userDao.findByUsername(username.trim());
            if (user == null) {
                return ResultInfo.fail("账号不存在");
            }

            // 【修改】已取消账号禁用校验，放开所有预设账号登录权限
            // if (user.getStatus() == null || user.getStatus() != Constants.STATUS_ENABLE) {
            //     return ResultInfo.fail("该账号已被禁用，请联系管理员");
            // }

            if (!MD5Util.verify(password, user.getPassword())) {
                return ResultInfo.fail("密码错误");
            }

            // 【新增】兼容历史数据：若账号 status 为空或非启用状态，登录时自动修正为启用，
            // 避免用户管理页面显示“禁用”造成误解（不阻断登录，仅做数据自愈）
            if (user.getStatus() == null || user.getStatus() != Constants.STATUS_ENABLE) {
                try {
                    userDao.updateStatus(user.getId(), Constants.STATUS_ENABLE);
                    user.setStatus(Constants.STATUS_ENABLE);
                } catch (SQLException ignore) {
                    // 状态修正失败不影响登录本身
                }
            }

            // 登录成功后不把密码留在 session 中
            user.setPassword(null);
            return ResultInfo.ok("登录成功", user);
        } catch (SQLException e) {
            e.printStackTrace();
            return ResultInfo.fail("登录失败：" + e.getMessage());
        }
    }

    /**
     * 【改动】精简后仅保留登录与基础查询，用户管理相关方法（新增/修改/重置密码/删除/分页）已删除
     */
    public User findById(Integer id) {
        try {
            return userDao.findById(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}

