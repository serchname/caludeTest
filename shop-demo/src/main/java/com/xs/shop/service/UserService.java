package com.xs.shop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.dto.UserDTO;
import com.xs.shop.entity.User;
import com.xs.shop.vo.UserVO;

/**
 * 用户服务接口
 * @author xs
 * @since 2026-03-04
 */
public interface UserService {

    /**
     * 用户注册
     * @param userDTO 用户信息
     * @return 注册成功的用户信息
     * @throws BusinessException 用户名已存在时抛出
     */
    UserVO register(UserDTO userDTO);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户 VO
     * @throws BusinessException 用户名或密码错误时抛出
     */
    UserVO login(String username, String password);

    /**
     * 根据 ID 查询用户
     * @param id 用户 ID
     * @return 用户 VO
     */
    UserVO getById(Long id);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新后的用户信息
     */
    UserVO update(User user);

    /**
     * 修改密码
     * @param userId 用户 ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 分页查询用户
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    Page<UserVO> listByPage(Integer current, Integer size);
}
