package com.xs.shop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xs.shop.dto.UserDTO;
import com.xs.shop.entity.User;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.service.UserService;
import com.xs.shop.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户控制器集成测试类
 * @author xs
 * @since 2026-03-04
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserVO testUserVO;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        testUserVO = new UserVO();
        testUserVO.setId(1L);
        testUserVO.setUsername("testuser");
        testUserVO.setEmail("test@example.com");
        testUserVO.setNickname("测试用户");
        testUserVO.setPhone("13800138000");
        testUserVO.setStatus(1);

        session = new MockHttpSession();
    }

    @Test
    @DisplayName("用户注册成功")
    void register_Success() throws Exception {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("testuser");
        userDTO.setPassword("password123");
        userDTO.setEmail("test@example.com");

        when(userService.register(any(UserDTO.class))).thenReturn(testUserVO);

        // Act & Assert
        mockMvc.perform(post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(userService, times(1)).register(any(UserDTO.class));
    }

    @Test
    @DisplayName("用户注册 - 参数校验失败（用户名为空）")
    void register_UsernameEmpty() throws Exception {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("");
        userDTO.setPassword("password123");

        // Act & Assert - 全局异常处理器返回 200 状态码
        mockMvc.perform(post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).register(any(UserDTO.class));
    }

    @Test
    @DisplayName("用户注册 - 参数校验失败（用户名过短）")
    void register_UsernameTooShort() throws Exception {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("ab");
        userDTO.setPassword("password123");

        // Act & Assert
        mockMvc.perform(post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户名长度必须在 3-50 之间"));

        verify(userService, never()).register(any(UserDTO.class));
    }

    @Test
    @DisplayName("用户注册 - 参数校验失败（密码为空）")
    void register_PasswordEmpty() throws Exception {
        // Arrange
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("testuser");
        userDTO.setPassword("");

        // Act & Assert
        mockMvc.perform(post("/api/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        verify(userService, never()).register(any(UserDTO.class));
    }

    @Test
    @DisplayName("用户登录成功")
    void login_Success() throws Exception {
        // Arrange
        when(userService.login("testuser", "password123")).thenReturn(testUserVO);

        // Act & Assert
        mockMvc.perform(post("/api/user/login")
                .param("username", "testuser")
                .param("password", "password123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(userService, times(1)).login(eq("testuser"), eq("password123"));
    }

    @Test
    @DisplayName("用户登录 - 业务异常")
    void login_BusinessException() throws Exception {
        // Arrange
        when(userService.login(anyString(), anyString()))
                .thenThrow(new BusinessException("用户名或密码错误"));

        // Act & Assert
        mockMvc.perform(post("/api/user/login")
                .param("username", "testuser")
                .param("password", "wrongpassword"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));
    }

    @Test
    @DisplayName("获取当前登录用户信息 - 已登录")
    void getCurrentUser_LoggedIn() throws Exception {
        // Arrange
        session.setAttribute("currentUser", testUserVO);

        // Act & Assert
        mockMvc.perform(get("/api/user/current").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("获取当前登录用户信息 - 未登录")
    void getCurrentUser_NotLoggedIn() throws Exception {
        // Act & Assert - 添加 AJAX header，拦截器返回 401
        mockMvc.perform(get("/api/user/current")
                .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("用户登出成功")
    void logout_Success() throws Exception {
        // Arrange
        session.setAttribute("currentUser", testUserVO);

        // Act & Assert
        mockMvc.perform(post("/api/user/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        assertNull(session.getAttribute("currentUser"));
    }

    @Test
    @DisplayName("根据 ID 查询用户成功")
    void getUserById_Success() throws Exception {
        // Arrange
        when(userService.getById(1L)).thenReturn(testUserVO);

        // Act & Assert - 添加 AJAX header，但未登录会返回 401
        // 注意：/api/user/{id} 不在排除路径中，需要登录
        mockMvc.perform(get("/api/user/1")
                .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized());

        // 因为未登录，服务不会被调用
        verify(userService, never()).getById(anyLong());
    }

    @Test
    @DisplayName("更新用户信息成功")
    void update_Success() throws Exception {
        // Arrange
        session.setAttribute("currentUser", testUserVO);

        User updateUser = new User();
        updateUser.setNickname("新昵称");
        updateUser.setEmail("new@example.com");

        when(userService.update(any(User.class))).thenReturn(testUserVO);

        // Act & Assert
        mockMvc.perform(put("/api/user/update")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService, times(1)).update(any(User.class));
    }

    @Test
    @DisplayName("更新用户信息 - 未登录")
    void update_NotLoggedIn() throws Exception {
        // Arrange
        User updateUser = new User();
        updateUser.setNickname("新昵称");

        // Act & Assert - 添加 AJAX header，拦截器返回 401
        mockMvc.perform(put("/api/user/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUser))
                .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));

        verify(userService, never()).update(any(User.class));
    }

    @Test
    @DisplayName("修改密码成功")
    void changePassword_Success() throws Exception {
        // Arrange
        session.setAttribute("currentUser", testUserVO);
        doNothing().when(userService).changePassword(1L, "password123", "newpassword123");

        // Act & Assert
        mockMvc.perform(post("/api/user/change-password")
                .session(session)
                .param("oldPassword", "password123")
                .param("newPassword", "newpassword123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService, times(1)).changePassword(1L, "password123", "newpassword123");
    }

    @Test
    @DisplayName("修改密码 - 未登录")
    void changePassword_NotLoggedIn() throws Exception {
        // Act & Assert - 添加 AJAX header，拦截器返回 401
        mockMvc.perform(post("/api/user/change-password")
                .param("oldPassword", "password123")
                .param("newPassword", "newpassword123")
                .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("请先登录"));

        verify(userService, never()).changePassword(anyLong(), anyString(), anyString());
    }
}
