package org.example.back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.back_end.entity.User;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.util.List;

public interface UserService extends IService<User> {
    User findByUserAccount(String userAccount);
    
    PageResponse<User> getUserList(PageRequest pageRequest);
    
    User getUserById(Long id);
    
    boolean updateUser(User user);
    
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    
    boolean changeUserStatus(Long userId, Integer status);
    
    boolean importUsers(List<User> users);
    
    List<User> getUsersFromExcel(byte[] fileBytes);
}