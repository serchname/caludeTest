package com.xs.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xs.shop.dto.UserDTO;
import com.xs.shop.entity.User;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.UserMapper;
import com.xs.shop.service.UserService;
import com.xs.shop.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现类
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserDTO userDTO) {
        log.info("用户注册：username={}", userDTO.getUsername());

        // 1. 检查用户名是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, userDTO.getUsername());
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 密码加密
        String encodedPassword = BCrypt.hashpw(userDTO.getPassword(), BCrypt.gensalt());

        // 3. 保存用户
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setPassword(encodedPassword);
        user.setStatus(1); // 默认启用

        userMapper.insert(user);

        // 4. 返回 VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);

        log.info("用户注册成功：userId={}", user.getId());
        return userVO;
    }

    @Override
    public UserVO login(String username, String password) {
        log.info("用户登录：username={}", username);

        // 1. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 2. 校验密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("用户已被禁用");
        }

        // 4. 返回 VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);

        log.info("用户登录成功：userId={}", user.getId());
        return userVO;
    }

    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO update(User user) {
        log.info("更新用户信息：userId={}", user.getId());

        User existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 只允许更新部分字段
        existUser.setNickname(user.getNickname());
        existUser.setEmail(user.getEmail());
        existUser.setPhone(user.getPhone());
        existUser.setAvatar(user.getAvatar());

        userMapper.updateById(existUser);

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(existUser, userVO);
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("修改密码：userId={}", userId);

        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BusinessException("密码长度不能少于 6 位");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 更新密码
        String encodedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        user.setPassword(encodedPassword);
        userMapper.updateById(user);

        log.info("密码修改成功：userId={}", userId);
    }

    @Override
    public Page<UserVO> listByPage(Integer current, Integer size) {
        Page<User> page = new Page<>(current, size);
        Page<User> userPage = userMapper.selectPage(page, null);

        Page<UserVO> result = new Page<>(current, size);
        result.setTotal(userPage.getTotal());

        for (User user : userPage.getRecords()) {
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            result.getRecords().add(userVO);
        }

        return result;
    }
}
