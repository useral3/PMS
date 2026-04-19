package org.example.back_end.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.example.back_end.common.PageRequest;
import org.example.back_end.common.PageResponse;
import org.example.back_end.entity.User;
import org.example.back_end.mapper.UserMapper;
import org.example.back_end.service.UserService;
import org.example.back_end.utils.MD5Util;

@Service
@Transactional
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User findByUserAccount(String userAccount) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("user_account", userAccount);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public PageResponse<User> getUserList(PageRequest pageRequest) {
        Page<User> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
        
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (pageRequest.getSortBy() != null && !pageRequest.getSortBy().isEmpty()) {
            if ("asc".equalsIgnoreCase(pageRequest.getSortOrder())) {
                wrapper.orderByAsc(pageRequest.getSortBy());
            } else {
                wrapper.orderByDesc(pageRequest.getSortBy());
            }
        } else {
            wrapper.orderByDesc("create_time");
        }
        
        Page<User> userPage = userMapper.selectPage(page, wrapper);
        return PageResponse.of(userPage.getTotal(), userPage.getRecords(), 
                             (int) userPage.getCurrent(), (int) userPage.getSize());
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public boolean updateUser(User user) {
        // 如果更新了密码，需要加密
        if (user.getUserPassword() != null && !user.getUserPassword().isEmpty()) {
            user.setUserPassword(MD5Util.encrypt(user.getUserPassword()));
        }
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        
        // 验证旧密码
        if (!MD5Util.encrypt(oldPassword).equals(user.getUserPassword())) {
            return false;
        }
        
        // 更新密码
        user.setUserPassword(MD5Util.encrypt(newPassword));
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    @Override
    public boolean changeUserStatus(Long userId, Integer status) {
        User user = new User();
        user.setId(userId);
        user.setUserStatus(status);
        user.setUpdateTime(java.time.LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    @Override
    public boolean importUsers(List<User> users) {
        for (User user : users) {
            // 检查用户账号是否已存在
            User existingUser = findByUserAccount(user.getUserAccount());
            if (existingUser == null) {
                // 设置默认密码并加密
                if (user.getUserPassword() == null || user.getUserPassword().isEmpty()) {
                    user.setUserPassword(MD5Util.encrypt("123456")); // 默认密码
                } else {
                    user.setUserPassword(MD5Util.encrypt(user.getUserPassword()));
                }
                
                // 设置创建时间和更新时间
                user.setCreateTime(java.time.LocalDateTime.now());
                user.setUpdateTime(java.time.LocalDateTime.now());
                
                // 插入用户
                userMapper.insert(user);
            }
        }
        return true;
    }

    @Override
    public List<User> getUsersFromExcel(byte[] fileBytes) {
        // 使用Apache POI解析Excel文件
        try {
            org.apache.poi.ss.usermodel.Workbook workbook = org.apache.poi.ss.usermodel.WorkbookFactory.create(new java.io.ByteArrayInputStream(fileBytes));
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0); // 获取第一个工作表
            
            List<User> userList = new ArrayList<>();
            
            // 从第二行开始读取数据（第一行是标题）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(i);
                if (row != null) {
                    User user = new User();
                    
                    // 假设Excel的列顺序是：账号、姓名、部门、角色ID、密码
                    if (row.getCell(0) != null) {
                        user.setUserAccount(getCellValueAsString(row.getCell(0)));
                    }
                    if (row.getCell(1) != null) {
                        user.setUserName(getCellValueAsString(row.getCell(1)));
                    }
                    if (row.getCell(2) != null) {
                        user.setDeptName(getCellValueAsString(row.getCell(2)));
                    }
                    if (row.getCell(3) != null) {
                        String roleIdStr = getCellValueAsString(row.getCell(3));
                        if (roleIdStr != null && !roleIdStr.isEmpty()) {
                            user.setRoleId(Integer.parseInt(roleIdStr));
                        }
                    }
                    if (row.getCell(4) != null) {
                        user.setUserPassword(getCellValueAsString(row.getCell(4)));
                    }
                    
                    // 设置默认状态为启用
                    user.setUserStatus(1);
                    
                    userList.add(user);
                }
            }
            
            workbook.close();
            return userList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>(); // 返回空列表表示失败
        }
    }

    // 辅助方法：获取单元格值为字符串
    private String getCellValueAsString(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // 处理数字，避免科学计数法
                    double numericValue = cell.getNumericCellValue();
                    // 如果是整数，转换为整数字符串
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}