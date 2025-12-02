package com.stydrops.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stydrops.backend.dto.*;
import com.stydrops.backend.entity.User;
import com.stydrops.backend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("Pruebas del Controlador de Usuarios")
@SuppressWarnings("null")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserResponse userResponse;
    private UserRequest userRequest;

    @BeforeEach
    void setUp() {
        userResponse = new UserResponse();
        userResponse.setId(1L);
        userResponse.setNombre("Usuario Test");
        userResponse.setCorreo("test@example.com");
        userResponse.setRol(User.Role.CLIENTE);
        userResponse.setLargoContraseña(13);

        userRequest = new UserRequest();
        userRequest.setNombre("Usuario Test");
        userRequest.setCorreo("test@example.com");
        userRequest.setContraseña("Password123!");
        userRequest.setRol(User.Role.CLIENTE);
    }

    @Test
    @DisplayName("Debería obtener todos los usuarios")
    void testGetAllUsers() throws Exception {
        // Arrange
        List<UserResponse> users = Arrays.asList(userResponse);
        when(userService.getAllUsers()).thenReturn(users);

        // Act & Assert
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].nombre").value("Usuario Test"))
                .andExpect(jsonPath("$[0].correo").value("test@example.com"));

        verify(userService, times(1)).getAllUsers();
    }

    @Test
    @DisplayName("Debería buscar usuarios con query parameter")
    void testSearchUsersWithQuery() throws Exception {
        // Arrange
        List<UserResponse> users = Arrays.asList(userResponse);
        when(userService.searchUsers("test")).thenReturn(users);

        // Act & Assert
        mockMvc.perform(get("/api/users")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre").value("Usuario Test"));

        verify(userService, times(1)).searchUsers("test");
    }

    @Test
    @DisplayName("Debería obtener un usuario por ID")
    void testGetUserById() throws Exception {
        // Arrange
        when(userService.getUserById(1L)).thenReturn(userResponse);

        // Act & Assert
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Usuario Test"))
                .andExpect(jsonPath("$.correo").value("test@example.com"))
                .andExpect(jsonPath("$.largoContraseña").value(13));

        verify(userService, times(1)).getUserById(1L);
    }

    @Test
    @DisplayName("Debería crear un nuevo usuario")
    void testCreateUser() throws Exception {
        // Arrange
        when(userService.createUser(any(UserRequest.class))).thenReturn(userResponse);

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Usuario Test"))
                .andExpect(jsonPath("$.correo").value("test@example.com"));

        verify(userService, times(1)).createUser(any(UserRequest.class));
    }

    @Test
    @DisplayName("Debería actualizar un usuario existente")
    void testUpdateUser() throws Exception {
        // Arrange
        when(userService.updateUser(anyLong(), any(UserRequest.class))).thenReturn(userResponse);

        // Act & Assert
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Usuario Test"));

        verify(userService, times(1)).updateUser(eq(1L), any(UserRequest.class));
    }

    @Test
    @DisplayName("Debería eliminar un usuario")
    void testDeleteUser() throws Exception {
        // Arrange
        doNothing().when(userService).deleteUser(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    @DisplayName("Debería realizar login exitoso")
    void testLogin() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setCorreo("test@example.com");
        loginRequest.setContraseña("Password123!");

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setId(1L);
        loginResponse.setNombre("Usuario Test");
        loginResponse.setCorreo("test@example.com");
        loginResponse.setRol(User.Role.CLIENTE);
        loginResponse.setToken("token_123");

        when(userService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.correo").value("test@example.com"))
                .andExpect(jsonPath("$.token").value("token_123"));

        verify(userService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("Debería solicitar recuperación de contraseña")
    void testForgotPassword() throws Exception {
        // Arrange
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setCorreo("test@example.com");

        ForgotPasswordResponse response = new ForgotPasswordResponse();
        response.setMensaje("Se ha enviado un código de validación");
        response.setCorreo("test@example.com");
        response.setToken("reset_token_123");

        when(userService.forgotPassword(any(ForgotPasswordRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/users/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Se ha enviado un código de validación"))
                .andExpect(jsonPath("$.correo").value("test@example.com"));

        verify(userService, times(1)).forgotPassword(any(ForgotPasswordRequest.class));
    }

    @Test
    @DisplayName("Debería restablecer contraseña")
    void testResetPassword() throws Exception {
        // Arrange
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setCorreo("test@example.com");
        request.setCodigo("StyDrops!");
        request.setNuevaContraseña("NewPassword123!");

        doNothing().when(userService).resetPassword(any(ResetPasswordRequest.class));

        // Act & Assert
        mockMvc.perform(post("/api/users/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Contraseña restablecida exitosamente"));

        verify(userService, times(1)).resetPassword(any(ResetPasswordRequest.class));
    }

    @Test
    @DisplayName("Debería validar datos requeridos al crear usuario")
    void testCreateUserValidation() throws Exception {
        // Arrange
        UserRequest invalidRequest = new UserRequest();
        // Campos vacíos para probar validación

        // Act & Assert
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any(UserRequest.class));
    }
}

