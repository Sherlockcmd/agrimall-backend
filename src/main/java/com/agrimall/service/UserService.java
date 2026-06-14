package com.agrimall.service;

import com.agrimall.dto.LoginRequest;
import com.agrimall.dto.RegisterRequest;
import com.agrimall.dto.UserUpdateProfileDTO;
import com.agrimall.entity.User;
import com.agrimall.vo.LoginVO;
import com.agrimall.vo.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {

    LoginVO login(LoginRequest req);

    void register(RegisterRequest req);

    UserVO getUserInfo(Long userId);

    void updateProfile(Long userId, UserUpdateProfileDTO dto);

    /** 创建用户（密码明文将在实现类中加密） */
    boolean createUser(User user);

    boolean updateUser(User user);

    boolean deleteUser(Long id);

    User getUserEntity(Long id);

    IPage<User> pageUsers(Page<User> page, String keyword);

    /** 后台分页：不含敏感字段，结构与 {@link UserVO} 一致 */
    IPage<UserVO> pageUserVOs(long current, long size, String keyword);

    /** 后台：启用/禁用用户 */
    void updateStatus(Long userId, Integer status);

    /** 后台：重置密码（明文由服务层加密） */
    void adminResetPassword(Long userId, String rawPassword);
}
