package org.example.back_end.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.example.back_end.entity.User;
import org.example.back_end.service.UserService;
import org.example.back_end.common.Result;
import org.example.back_end.common.PageResponse;
import org.example.back_end.common.PageRequest;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public Result<String> createUser(@RequestBody User user) {
        boolean success = userService.save(user);
        if (success) {
            return Result.success("用户创建成功");
        }
        return Result.error("用户创建失败");
    }

    @GetMapping("/list")
    public PageResponse<User> getUserList(PageRequest pageRequest) {
        return userService.getUserList(pageRequest);
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @PutMapping("/{id}")
    public Result<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @PutMapping("/{id}/password")
    public Result<String> changePassword(@PathVariable Long id, @RequestBody Map<String, String> passwordInfo) {
        String oldPassword = passwordInfo.get("oldPassword");
        String newPassword = passwordInfo.get("newPassword");
        boolean success = userService.changePassword(id, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error("密码修改失败");
    }

    @PutMapping("/{id}/status")
    public Result<String> changeUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusInfo) {
        Integer status = statusInfo.get("status");
        boolean success = userService.changeUserStatus(id, status);
        if (success) {
            return Result.success("用户状态更新成功");
        }
        return Result.error("用户状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success("用户删除成功");
        }
        return Result.error("用户删除失败");
    }

    @PostMapping("/import")
    public Result<String> importUsers(@RequestParam("file") MultipartFile file) {
        try {
            byte[] fileBytes = file.getBytes();
            java.util.List<User> users = userService.getUsersFromExcel(fileBytes);
            boolean success = userService.importUsers(users);
            if (success) {
                return Result.success("用户导入成功");
            }
            return Result.error("用户导入失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}