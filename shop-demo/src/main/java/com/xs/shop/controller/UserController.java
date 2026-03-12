package com.xs.shop.controller;

import com.xs.shop.dto.UserDTO;
import com.xs.shop.entity.User;
import com.xs.shop.service.UserService;
import com.xs.shop.vo.Result;
import com.xs.shop.vo.UserVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 处理用户注册、登录、信息管理等相关请求
 * @author xs
 * @since 2026-03-04
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param userDTO 用户注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Valid UserDTO userDTO) {
        log.info("用户注册请求：username={}", userDTO.getUsername());
        UserVO userVO = userService.register(userDTO);
        return Result.success(userVO);
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @param session HTTP 会话
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<UserVO> login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session) {
        log.info("用户登录请求：username={}", username);
        UserVO userVO = userService.login(username, password);
        // 将用户信息存入 session
        session.setAttribute("currentUser", userVO);
        return Result.success(userVO);
    }

    /**
     * 用户登出
     * @param session HTTP 会话
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.removeAttribute("currentUser");
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     * @param session HTTP 会话
     * @return 用户信息
     */
    @GetMapping("/current")
    public Result<UserVO> getCurrentUser(HttpSession session) {
        UserVO userVO = (UserVO) session.getAttribute("currentUser");
        if (userVO == null) {
            return Result.error(401, "未登录");
        }
        return Result.success(userVO);
    }

    /**
     * 根据 ID 查询用户
     * @param id 用户 ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getById(id);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     * @param session HTTP 会话
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<UserVO> update(@RequestBody User user, HttpSession session) {
        UserVO currentUser = (UserVO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        user.setId(currentUser.getId());
        UserVO updatedUser = userService.update(user);
        // 更新 session 中的用户信息
        session.setAttribute("currentUser", updatedUser);
        return Result.success(updatedUser);
    }

    /**
     * 修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @param session HTTP 会话
     * @return 修改结果
     */
    @PostMapping("/change-password")
    public Result<Void> changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            HttpSession session) {
        UserVO currentUser = (UserVO) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "请先登录");
        }
        userService.changePassword(currentUser.getId(), oldPassword, newPassword);
        return Result.success();
    }
}
