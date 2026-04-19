package org.example.back_end.service;

import org.example.back_end.entity.User;
import org.example.back_end.common.Result;

public interface AuthService {
    Result<String> login(String userAccount, String userPassword);
    
    Result<String> logout();
    
    User verifyToken(String token);
}