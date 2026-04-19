package org.example.back_end.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String userAccount; // 用户账号
    
    private String userPassword; // 用户密码（加密存储）
    
    private String userName; // 用户姓名
    
    private String deptName; // 部门名称
    
    private Integer roleId; // 角色ID
    
    private Integer userStatus; // 用户状态 0-禁用 1-启用
    
    private LocalDateTime createTime; // 创建时间
    
    private LocalDateTime updateTime; // 更新时间
}