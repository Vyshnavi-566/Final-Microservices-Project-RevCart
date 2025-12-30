package com.revtickets.user.controller;

import com.revtickets.user.model.User;
import com.revtickets.user.service.UserService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setPhone("1234567890");
        testUser.setRole(User.Role.USER);
        testUser.setIsBlocked(false);
    }

    @Test
    public void testGetUserById() {
        when(userService.getUserById(1L)).thenReturn(testUser);

        ResponseEntity<User> response = userController.getUserById(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().getId(), testUser.getId());
        verify(userService).getUserById(1L);
    }

    @Test
    public void testGetUserByEmail() {
        when(userService.getUserByEmail("test@example.com")).thenReturn(testUser);

        ResponseEntity<User> response = userController.getUserByEmail("test@example.com");

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().getEmail(), testUser.getEmail());
        verify(userService).getUserByEmail("test@example.com");
    }

    @Test
    public void testGetAllUsers() {
        List<User> users = Arrays.asList(testUser);
        when(userService.getAllUsers()).thenReturn(users);

        ResponseEntity<List<User>> response = userController.getAllUsers();

        assertEquals(response.getStatusCodeValue(), 200);
        assertEquals(response.getBody().size(), 1);
        verify(userService).getAllUsers();
    }

    @Test
    public void testUpdateUser() {
        User updateUser = new User();
        updateUser.setName("Updated Name");
        updateUser.setPhone("9876543210");

        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(testUser);

        ResponseEntity<User> response = userController.updateUser(1L, updateUser);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(userService).updateUser(eq(1L), any(User.class));
    }

    @Test
    public void testUpdateProfile() {
        testUser.setName("Updated Profile");
        when(userService.updateUser(eq(1L), any(User.class))).thenReturn(testUser);

        ResponseEntity<User> response = userController.updateProfile(testUser);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(userService).updateUser(eq(1L), any(User.class));
    }

    @Test
    public void testBlockUser() {
        doNothing().when(userService).blockUser(1L);

        ResponseEntity<Void> response = userController.blockUser(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(userService).blockUser(1L);
    }

    @Test
    public void testUnblockUser() {
        doNothing().when(userService).unblockUser(1L);

        ResponseEntity<Void> response = userController.unblockUser(1L);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(userService).unblockUser(1L);
    }

    @Test
    public void testUpdatePassword() {
        Map<String, String> request = new HashMap<>();
        request.put("password", "newPassword");

        doNothing().when(userService).updatePassword(1L, "newPassword");

        ResponseEntity<Void> response = userController.updatePassword(1L, request);

        assertEquals(response.getStatusCodeValue(), 200);
        verify(userService).updatePassword(1L, "newPassword");
    }

    @Test
    public void testValidateUser() {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "test@example.com");
        credentials.put("password", "password");

        when(userService.validateUser("test@example.com", "password")).thenReturn(testUser);

        ResponseEntity<Map<String, Object>> response = userController.validateUser(credentials);

        assertEquals(response.getStatusCodeValue(), 200);
        Map<String, Object> body = response.getBody();
        assertEquals(body.get("id"), 1L);
        assertEquals(body.get("email"), "test@example.com");
        verify(userService).validateUser("test@example.com", "password");
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testValidateUserMissingCredentials() {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "test@example.com");

        userController.validateUser(credentials);
    }

    @Test
    public void testCreateUser() {
        Map<String, Object> request = new HashMap<>();
        request.put("name", "New User");
        request.put("email", "new@example.com");
        request.put("password", "password");
        request.put("phone", "1234567890");

        User newUser = new User();
        newUser.setId(2L);
        newUser.setName("New User");
        newUser.setEmail("new@example.com");
        newUser.setPhone("1234567890");
        newUser.setRole(User.Role.USER);
        newUser.setIsBlocked(false);

        when(userService.createUser(any(User.class))).thenReturn(newUser);

        ResponseEntity<Map<String, Object>> response = userController.createUser(request);

        assertEquals(response.getStatusCodeValue(), 200);
        Map<String, Object> body = response.getBody();
        assertEquals(body.get("id"), 2L);
        assertEquals(body.get("email"), "new@example.com");
        verify(userService).createUser(any(User.class));
    }

    @Test
    public void testCreateAdminUser() {
        Map<String, Object> request = new HashMap<>();
        request.put("name", "Admin User");
        request.put("email", "admin@revtickets.com");
        request.put("password", "password");
        request.put("phone", "1234567890");

        User adminUser = new User();
        adminUser.setId(3L);
        adminUser.setName("Admin User");
        adminUser.setEmail("admin@revtickets.com");
        adminUser.setPhone("1234567890");
        adminUser.setRole(User.Role.ADMIN);
        adminUser.setIsBlocked(false);

        when(userService.createUser(any(User.class))).thenReturn(adminUser);

        ResponseEntity<Map<String, Object>> response = userController.createUser(request);

        assertEquals(response.getStatusCodeValue(), 200);
        Map<String, Object> body = response.getBody();
        assertEquals(body.get("role"), "ADMIN");
        verify(userService).createUser(any(User.class));
    }
}