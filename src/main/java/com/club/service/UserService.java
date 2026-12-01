package com.club.service;

import com.club.dao.UserDao;
import com.club.exception.BizException;
import com.club.model.User;

/**
 * 用户业务层：登录校验。
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    /**
     * 校验账号密码，成功返回用户信息，失败抛出业务异常。
     */
    public User login(String account, String password) {
        if (account == null || account.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new BizException("账号和密码不能为空");
        }
        User user = userDao.authenticate(account.trim(), password);
        if (user == null) {
            throw new BizException("账号或密码错误");
        }
        return user;
    }
}
