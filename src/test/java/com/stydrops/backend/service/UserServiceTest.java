package com.stydrops.backend.service;

import com.stydrops.backend.dto.UserRequest;
import com.stydrops.backend.dto.UserResponse;
import com.stydrops.backend.entity.User;
import com.stydrops.backend.exception.ResourceNotFoundException;
import com.stydrops.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas del Servicio de Usuarios")
@SuppressWarnings("null")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setNombre("Usuario Test");
        testUser.setCorreo("test@example.com");
        testUser.setContraseña("Password123!");
        testUser.setRol(User.Role.CLIENTE);

        userRequest = new UserRequest();
        userRequest.setNombre("Usuario Test");
        userRequest.setCorreo("test@example.com");
        userRequest.setContraseña("Password123!");
        userRequest.setRol(User.Role.CLIENTE);
    }

    @Test
    @DisplayName("Debería obtener todos los usuarios")
    void testGetAllUsers() {
        // Arrange
        User user2 = new User();
        user2.setId(2L);
        user2.setNombre("Usuario 2");
        user2.setCorreo("user2@example.com");
        user2.setContraseña("Password123!");
        user2.setRol(User.Role.ADMIN);

        when(userRepository.findAll()).thenReturn(Arrays.asList(testUser, user2));

        // Act
        List<UserResponse> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debería obtener un usuario por ID")
    void testGetUserById() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        UserResponse result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getNombre(), result.getNombre());
        assertEquals(testUser.getCorreo(), result.getCorreo());
        assertEquals(testUser.getRol(), result.getRol());
        assertNotNull(result.getLargoContraseña());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Debería lanzar excepción cuando el usuario no existe")
    void testGetUserByIdNotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserById(999L);
        });
        verify(userRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Debería buscar usuarios por nombre o email")
    void testSearchUsers() {
        // Arrange
        when(userRepository.searchByNameOrEmail("test")).thenReturn(Arrays.asList(testUser));

        // Act
        List<UserResponse> result = userService.searchUsers("test");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUser.getNombre(), result.get(0).getNombre());
        verify(userRepository, times(1)).searchByNameOrEmail("test");
    }

    @Test
    @DisplayName("Debería crear un nuevo usuario")
    @SuppressWarnings("null")
    void testCreateUser() {
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        UserResponse result = userService.createUser(userRequest);

        // Assert
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getNombre(), result.getNombre());
        assertEquals(testUser.getCorreo(), result.getCorreo());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    @DisplayName("Debería actualizar un usuario existente")
    @SuppressWarnings("null")
    void testUpdateUser() {
        // Arrange
        UserRequest updateRequest = new UserRequest();
        updateRequest.setNombre("Usuario Actualizado");
        updateRequest.setCorreo("updated@example.com");
        updateRequest.setContraseña("NewPassword123!");
        updateRequest.setRol(User.Role.ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        UserResponse result = userService.updateUser(1L, updateRequest);

        // Assert
        assertNotNull(result);
        verify(userRepository, times(1)).findById(1L);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Debería lanzar excepción al actualizar usuario inexistente")
    void testUpdateUserNotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.updateUser(999L, userRequest);
        });
        verify(userRepository, times(1)).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debería eliminar un usuario")
    void testDeleteUser() {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(1L);

        // Act
        userService.deleteUser(1L);

        // Assert
        verify(userRepository, times(1)).existsById(1L);
        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debería lanzar excepción al eliminar usuario inexistente")
    void testDeleteUserNotFound() {
        // Arrange
        when(userRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteUser(999L);
        });
        verify(userRepository, times(1)).existsById(999L);
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Debería calcular correctamente el largo de la contraseña")
    void testPasswordLengthCalculation() {
        // Arrange
        testUser.setContraseña("Password123!");
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        UserResponse result = userService.getUserById(1L);

        // Assert
        assertNotNull(result.getLargoContraseña());
        assertEquals(13, result.getLargoContraseña());
    }
}

