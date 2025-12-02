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

/**
 * Tests unitarios enfocados en funcionalidades de administración de usuarios.
 * Estos tests validan las operaciones CRUD que un administrador puede realizar.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de Administración de Usuarios")
@SuppressWarnings("null")
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User adminUser;
    private User clienteUser;
    private UserRequest adminRequest;
    private UserRequest clienteRequest;

    @BeforeEach
    void setUp() {
        // Configurar usuario administrador
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setNombre("Admin Test");
        adminUser.setCorreo("admin@stydrops.com");
        adminUser.setContraseña("Admin123!");
        adminUser.setRol(User.Role.ADMIN);

        // Configurar usuario cliente
        clienteUser = new User();
        clienteUser.setId(2L);
        clienteUser.setNombre("Cliente Test");
        clienteUser.setCorreo("cliente@example.com");
        clienteUser.setContraseña("Cliente123!");
        clienteUser.setRol(User.Role.CLIENTE);

        // Configurar request para crear admin
        adminRequest = new UserRequest();
        adminRequest.setNombre("Nuevo Admin");
        adminRequest.setCorreo("nuevo.admin@stydrops.com");
        adminRequest.setContraseña("Admin123!");
        adminRequest.setRol(User.Role.ADMIN);

        // Configurar request para crear cliente
        clienteRequest = new UserRequest();
        clienteRequest.setNombre("Nuevo Cliente");
        clienteRequest.setCorreo("nuevo.cliente@example.com");
        clienteRequest.setContraseña("Cliente123!");
        clienteRequest.setRol(User.Role.CLIENTE);
    }

    @Test
    @DisplayName("Admin: Debería obtener lista completa de usuarios con diferentes roles")
    void testAdminGetAllUsersWithRoles() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Arrays.asList(adminUser, clienteUser));

        // Act
        List<UserResponse> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // Verificar que se incluyen ambos roles
        boolean hasAdmin = result.stream()
                .anyMatch(u -> u.getRol() == User.Role.ADMIN);
        boolean hasCliente = result.stream()
                .anyMatch(u -> u.getRol() == User.Role.CLIENTE);
        
        assertTrue(hasAdmin, "Debe incluir usuarios con rol ADMIN");
        assertTrue(hasCliente, "Debe incluir usuarios con rol CLIENTE");
        
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Admin: Debería crear un nuevo usuario con rol ADMIN")
    void testAdminCreateUserWithAdminRole() {
        // Arrange
        User newAdmin = new User();
        newAdmin.setId(3L);
        newAdmin.setNombre(adminRequest.getNombre());
        newAdmin.setCorreo(adminRequest.getCorreo());
        newAdmin.setContraseña(adminRequest.getContraseña());
        newAdmin.setRol(User.Role.ADMIN);

        when(userRepository.save(any(User.class))).thenReturn(newAdmin);

        // Act
        UserResponse result = userService.createUser(adminRequest);

        // Assert
        assertNotNull(result);
        assertEquals(adminRequest.getNombre(), result.getNombre());
        assertEquals(adminRequest.getCorreo(), result.getCorreo());
        assertEquals(User.Role.ADMIN, result.getRol());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Admin: Debería crear un nuevo usuario con rol CLIENTE")
    void testAdminCreateUserWithClienteRole() {
        // Arrange
        User newCliente = new User();
        newCliente.setId(4L);
        newCliente.setNombre(clienteRequest.getNombre());
        newCliente.setCorreo(clienteRequest.getCorreo());
        newCliente.setContraseña(clienteRequest.getContraseña());
        newCliente.setRol(User.Role.CLIENTE);

        when(userRepository.save(any(User.class))).thenReturn(newCliente);

        // Act
        UserResponse result = userService.createUser(clienteRequest);

        // Assert
        assertNotNull(result);
        assertEquals(clienteRequest.getNombre(), result.getNombre());
        assertEquals(clienteRequest.getCorreo(), result.getCorreo());
        assertEquals(User.Role.CLIENTE, result.getRol());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Admin: Debería actualizar el rol de un usuario existente")
    void testAdminUpdateUserRole() {
        // Arrange
        UserRequest updateRequest = new UserRequest();
        updateRequest.setNombre(clienteUser.getNombre());
        updateRequest.setCorreo(clienteUser.getCorreo());
        updateRequest.setContraseña(clienteUser.getContraseña());
        updateRequest.setRol(User.Role.ADMIN); // Cambiar de CLIENTE a ADMIN

        when(userRepository.findById(2L)).thenReturn(Optional.of(clienteUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            return saved;
        });

        // Act
        UserResponse result = userService.updateUser(2L, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(User.Role.ADMIN, result.getRol());
        verify(userRepository, times(1)).findById(2L);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Admin: Debería eliminar un usuario existente")
    void testAdminDeleteUser() {
        // Arrange
        when(userRepository.existsById(2L)).thenReturn(true);
        doNothing().when(userRepository).deleteById(2L);

        // Act
        userService.deleteUser(2L);

        // Assert
        verify(userRepository, times(1)).existsById(2L);
        verify(userRepository, times(1)).deleteById(2L);
    }

    @Test
    @DisplayName("Admin: Debería obtener detalles completos de un usuario por ID")
    void testAdminGetUserDetailsById() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        // Act
        UserResponse result = userService.getUserById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(adminUser.getId(), result.getId());
        assertEquals(adminUser.getNombre(), result.getNombre());
        assertEquals(adminUser.getCorreo(), result.getCorreo());
        assertEquals(adminUser.getRol(), result.getRol());
        assertNotNull(result.getLargoContraseña());
        assertEquals(10, result.getLargoContraseña()); // "Admin123!" tiene 10 caracteres
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Admin: Debería buscar usuarios por nombre o email")
    void testAdminSearchUsersByNameOrEmail() {
        // Arrange
        when(userRepository.searchByNameOrEmail("admin")).thenReturn(Arrays.asList(adminUser));
        when(userRepository.searchByNameOrEmail("cliente@example.com")).thenReturn(Arrays.asList(clienteUser));

        // Act - Buscar por nombre
        List<UserResponse> resultByName = userService.searchUsers("admin");

        // Assert - Buscar por nombre
        assertNotNull(resultByName);
        assertEquals(1, resultByName.size());
        assertEquals("Admin Test", resultByName.get(0).getNombre());

        // Act - Buscar por email
        List<UserResponse> resultByEmail = userService.searchUsers("cliente@example.com");

        // Assert - Buscar por email
        assertNotNull(resultByEmail);
        assertEquals(1, resultByEmail.size());
        assertEquals("cliente@example.com", resultByEmail.get(0).getCorreo());

        verify(userRepository, times(1)).searchByNameOrEmail("admin");
        verify(userRepository, times(1)).searchByNameOrEmail("cliente@example.com");
    }

    @Test
    @DisplayName("Admin: Debería lanzar excepción al intentar eliminar usuario inexistente")
    void testAdminDeleteNonExistentUser() {
        // Arrange
        when(userRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            userService.deleteUser(999L);
        });

        verify(userRepository, times(1)).existsById(999L);
        verify(userRepository, never()).deleteById(anyLong());
    }
}

