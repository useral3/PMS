package org.example.back_end.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.example.back_end.entity.User;
import org.example.back_end.service.AuthService;
import org.example.back_end.service.UserService;
import org.example.back_end.common.Result;
import org.example.back_end.utils.MD5Util;
import org.example.back_end.utils.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserService userService;

    @Override
    public Result<String> login(String userAccount, String userPassword) {
        // 验证用户账号是否存在
        User user = userService.findByUserAccount(userAccount);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 验证密码是否正确
        String encryptedPassword = MD5Util.encrypt(userPassword);
        if (!encryptedPassword.equals(user.getUserPassword())) {
            return Result.error("密码错误");
        }

        // 检查用户状态
        if (user.getUserStatus() != 1) {
            return Result.error("用户已被禁用");
        }

        // 生成JWT令牌
        String token = JwtUtil.generateToken(user.getId(), user.getUserAccount());

        return Result.success("登录成功", token);
    }

    @Override
    public Result<String> logout() {
        // 在实际项目中，可以将token加入黑名单或者存入Redis设置过期时间
        return Result.success("退出成功");
    }

    @Override
    public User verifyToken(String token) {
        if (!JwtUtil.validateToken(token)) {
            return null;
        }

        String username = JwtUtil.getUsernameFromToken(token);
        if (username == null) {
            return null;
        }

        return userService.findByUserAccount(username);
    }
}