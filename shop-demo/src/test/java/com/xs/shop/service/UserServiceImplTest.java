package com.xs.shop.service;

import com.xs.shop.dto.UserDTO;
import com.xs.shop.entity.User;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.UserMapper;
import com.xs.shop.service.impl.UserServiceImpl;
import com.xs.shop.vo.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务单元测试类
 * @author xs
 * @since 2026-03-04
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDTO testUserDTO;
    private User testUser;
    private UserVO testUserVO;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testUserDTO = new UserDTO();
        testUserDTO.setUsername("testuser");
        testUserDTO.setPassword("password123");
        testUserDTO.setEmail("test@example.com");
        testUserDTO.setNickname("测试用户");
        testUserDTO.setPhone("13800138000");

        // 使用 BCrypt 加密密码
        String encodedPassword = BCrypt.hashpw("password123", BCrypt.gensalt());

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(encodedPassword);
        testUser.setEmail("test@example.com");
        testUser.setNickname("测试用户");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);

        testUserVO = new UserVO();
        testUserVO.setId(1L);
        testUserVO.setUsername("testuser");
        testUserVO.setEmail("test@example.com");
        testUserVO.setNickname("测试用户");
        testUserVO.setPhone("13800138000");
        testUserVO.setStatus(1);
    }

    @Test
    @DisplayName("用户注册成功")
    void register_Success() {
        // Arrange
        when(userMapper.selectOne(any())).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        });

        // Act
        UserVO result = userService.register(testUserDTO);

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void register_UsernameAlreadyExists() {
        // Arrange
        User existingUser = new User();
        existingUser.setId(99L);
        existingUser.setUsername("testuser");
        when(userMapper.selectOne(any())).thenReturn(existingUser);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.register(testUserDTO);
        });
        assertEquals("用户名已存在", exception.getMessage());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("用户登录成功")
    void login_Success() {
        // Arrange
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // Act
        UserVO result = userService.login("testuser", "password123");

        // Assert
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("用户登录 - 用户不存在")
    void login_UserNotFound() {
        // Arrange
        when(userMapper.selectOne(any())).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login("testuser", "password123");
        });
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("用户登录 - 密码错误")
    void login_WrongPassword() {
        // Arrange
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login("testuser", "wrongpassword");
        });
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("用户登录 - 用户被禁用")
    void login_UserDisabled() {
        // Arrange
        testUser.setStatus(0);
        when(userMapper.selectOne(any())).thenReturn(testUser);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login("testuser", "password123");
        });
        assertEquals("用户已被禁用", exception.getMessage());
    }

    @Test
    @DisplayName("根据 ID 查询用户成功")
    void getById_Success() {
        // Arrange
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // Act
        UserVO result = userService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUsername());
    }

    @Test
    @DisplayName("根据 ID 查询用户 - 用户不存在")
    void getById_UserNotFound() {
        // Arrange
        when(userMapper.selectById(1L)).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getById(1L);
        });
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("更新用户信息成功")
    void update_Success() {
        // Arrange
        User updateUser = new User();
        updateUser.setId(1L);
        updateUser.setNickname("新昵称");
        updateUser.setEmail("new@example.com");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // Act
        UserVO result = userService.update(updateUser);

        // Assert
        assertNotNull(result);
        verify(userMapper, times(1)).selectById(1L);
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("更新用户信息 - 用户不存在")
    void update_UserNotFound() {
        // Arrange
        User updateUser = new User();
        updateUser.setId(1L);
        when(userMapper.selectById(1L)).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.update(updateUser);
        });
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("修改密码成功")
    void changePassword_Success() {
        // Arrange
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        // Act
        userService.changePassword(1L, "password123", "newpassword123");

        // Assert
        verify(userMapper, times(1)).selectById(1L);
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    @DisplayName("修改密码 - 新密码过短")
    void changePassword_NewPasswordTooShort() {
        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.changePassword(1L, "password123", "123");
        });
        assertEquals("密码长度不能少于 6 位", exception.getMessage());
    }

    @Test
    @DisplayName("修改密码 - 旧密码错误")
    void changePassword_WrongOldPassword() {
        // Arrange
        when(userMapper.selectById(1L)).thenReturn(testUser);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.changePassword(1L, "wrongpassword", "newpassword123");
        });
        assertEquals("旧密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("修改密码 - 用户不存在")
    void changePassword_UserNotFound() {
        // Arrange
        when(userMapper.selectById(1L)).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.changePassword(1L, "password123", "newpassword123");
        });
        assertEquals("用户不存在", exception.getMessage());
    }
}