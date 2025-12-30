package com.revtickets.user.service;

import com.revtickets.user.model.User;
import com.revtickets.user.repository.UserRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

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
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(result.getId(), testUser.getId());
        assertEquals(result.getEmail(), testUser.getEmail());
        verify(userRepository).findById(1L);
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testGetUserByIdNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        userService.getUserById(1L);
    }

    @Test
    public void testGetUserByEmail() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        User result = userService.getUserByEmail("test@example.com");

        assertNotNull(result);
        assertEquals(result.getEmail(), testUser.getEmail());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testGetUserByEmailNotFound() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());

        userService.getUserByEmail("test@example.com");
    }

    @Test
    public void testGetAllUsers() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(result.size(), 1);
        assertEquals(result.get(0).getId(), testUser.getId());
        verify(userRepository).findAll();
    }

    @Test
    public void testUpdateUser() {
        User updateDetails = new User();
        updateDetails.setName("Updated Name");
        updateDetails.setPhone("9876543210");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.updateUser(1L, updateDetails);

        assertEquals(result.getName(), "Updated Name");
        assertEquals(result.getPhone(), "9876543210");
        verify(userRepository).save(testUser);
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testUpdateUserEmailExists() {
        User updateDetails = new User();
        updateDetails.setEmail("existing@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        userService.updateUser(1L, updateDetails);
    }

    @Test
    public void testBlockUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.blockUser(1L);

        assertTrue(testUser.getIsBlocked());
        verify(userRepository).save(testUser);
    }

    @Test
    public void testValidateUser() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);

        User result = userService.validateUser("test@example.com", "password");

        assertNotNull(result);
        assertEquals(result.getEmail(), testUser.getEmail());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testValidateUserInvalidPassword() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        userService.validateUser("test@example.com", "wrongpassword");
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testValidateUserBlocked() {
        testUser.setIsBlocked(true);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);

        userService.validateUser("test@example.com", "password");
    }

    @Test
    public void testCreateUser() {
        User newUser = new User();
        newUser.setName("New User");
        newUser.setEmail("new@example.com");
        newUser.setPassword("password");

        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(newUser);

        User result = userService.createUser(newUser);

        assertNotNull(result);
        assertFalse(result.getIsBlocked());
        verify(userRepository).save(newUser);
    }

    @Test(expectedExceptions = RuntimeException.class)
    public void testCreateUserEmailExists() {
        User newUser = new User();
        newUser.setEmail("existing@example.com");

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        userService.createUser(newUser);
    }

    @Test
    public void testUpdatePassword() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updatePassword(1L, "newPassword");

        assertEquals(testUser.getPassword(), "newEncodedPassword");
        verify(userRepository).save(testUser);
    }
}