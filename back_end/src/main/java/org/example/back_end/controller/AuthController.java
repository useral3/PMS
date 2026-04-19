package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.back_end.service.AuthService;
import org.example.back_end.common.Result;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<String> login(@RequestBody Map<String, String> loginInfo) {
        String userAccount = loginInfo.get("userAccount");
        String userPassword = loginInfo.get("userPassword");
        return authService.login(userAccount, userPassword);
    }

    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        return authService.logout();
    }
}