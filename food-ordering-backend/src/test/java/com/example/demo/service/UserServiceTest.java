package com.example.demo.service;

import com.example.demo.dao.UserDAO;
import com.example.demo.model.User;
import com.example.demo.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldReturnAllUsersFromDao() {
        List<User> users = List.of(new User());
        when(userDAO.getAllUsers()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(users, result);
        verify(userDAO).getAllUsers();
    }

    @Test
    void shouldToggleBlockedStateForUser() {
        User user = new User();
        user.setUserId(7);
        user.setBlocked(false);

        when(userDAO.getUserById(7)).thenReturn(user);
        when(userDAO.setUserBlocked(7, true)).thenReturn(1);

        boolean result = userService.toggleUserBlock(7);

        assertTrue(result);
        verify(userDAO).setUserBlocked(7, true);
    }

    @Test
    void shouldRejectLoginWhenUserIsBlocked() {
        User user = new User();
        user.setEmail("blocked@example.com");
        user.setBlocked(true);
        user.setPassword("encoded");

        when(userDAO.findByEmail("blocked@example.com")).thenReturn(user);

        com.example.demo.model.LoginRequest request = new com.example.demo.model.LoginRequest();
        request.setEmail("blocked@example.com");
        request.setPassword("pw");

        var response = userService.login(request);

        assertNull(response);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void shouldCreateDefaultAdminWhenNoAdminExists() {
        when(userDAO.findByEmail("admin@example.com")).thenReturn(null);
        when(userDAO.registerUser(org.mockito.ArgumentMatchers.any(User.class))).thenReturn(1);

        userService.ensureDefaultAdmin();

        verify(userDAO).registerUser(org.mockito.ArgumentMatchers.any(User.class));
    }
}
