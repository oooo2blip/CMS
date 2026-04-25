package com.cms.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.blog.dto.LoginDTO;
import com.cms.blog.dto.RegisterDTO;
import com.cms.blog.dto.UpdatePasswordDTO;
import com.cms.blog.dto.UpdateProfileDTO;
import com.cms.blog.entity.User;
import com.cms.blog.vo.LoginVO;
import com.cms.blog.vo.UserVO;

import java.util.List;

public interface UserService extends IService<User> {

    LoginVO login(LoginDTO loginDTO);

    UserVO register(RegisterDTO registerDTO);

    UserVO getCurrentUser(Long userId);

    Page<UserVO> pageUsers(Page<User> page, String keyword, Integer status);

    UserVO getUserById(Long id);

    boolean updateUserStatus(Long id, Integer status);

    boolean resetPassword(Long id, String newPassword);

    boolean checkUsernameExists(String username);

    UserVO updateProfile(Long userId, UpdateProfileDTO dto);

    boolean updatePassword(Long userId, UpdatePasswordDTO dto);

    UserVO toUserVO(User user);
}
