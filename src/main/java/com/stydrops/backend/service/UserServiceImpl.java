package com.stydrops.backend.service;

import com.stydrops.backend.dto.ForgotPasswordRequest;
import com.stydrops.backend.dto.ForgotPasswordResponse;
import com.stydrops.backend.dto.LoginRequest;
import com.stydrops.backend.dto.LoginResponse;
import com.stydrops.backend.dto.ResetPasswordRequest;
import com.stydrops.backend.dto.UserRequest;
import com.stydrops.backend.dto.UserResponse;
import com.stydrops.backend.entity.User;
import com.stydrops.backend.exception.ResourceNotFoundException;
import com.stydrops.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    
    // Almacenamiento temporal de tokens de recuperación (en producción usar cache o BD)
    private static final Map<String, String> resetTokens = new HashMap<>();
    
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        return convertToResponse(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> searchUsers(String query) {
        return userRepository.searchByNameOrEmail(query).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @SuppressWarnings("null")
    public UserResponse createUser(UserRequest userRequest) {
        User user = convertToEntity(userRequest);
        User savedUser = userRepository.save(user);
        return convertToResponse(savedUser);
    }
    
    @Override
    @SuppressWarnings("null")
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        
        user.setNombre(userRequest.getNombre());
        user.setCorreo(userRequest.getCorreo());
        user.setContraseña(userRequest.getContraseña());
        user.setRol(userRequest.getRol());
        
        User updatedUser = userRepository.save(user);
        return convertToResponse(updatedUser);
    }
    
    @Override
    @SuppressWarnings("null")
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario", id);
        }
        userRepository.deleteById(id);
    }
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByCorreo(loginRequest.getCorreo())
                .orElseThrow(() -> new ResourceNotFoundException("Credenciales inválidas"));
        
        // Validar contraseña (en texto plano por ahora)
        if (!user.getContraseña().equals(loginRequest.getContraseña())) {
            throw new ResourceNotFoundException("Credenciales inválidas");
        }
        
        // Generar token simulado
        String token = "token_" + user.getId() + "_" + System.currentTimeMillis();
        
        return new LoginResponse(
                user.getId(),
                user.getNombre(),
                user.getCorreo(),
                user.getRol(),
                token
        );
    }
    
    @Override
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByCorreo(request.getCorreo())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        // Generar token de recuperación único
        String resetToken = UUID.randomUUID().toString();
        
        // Almacenar token asociado al correo (en producción usar cache con expiración)
        resetTokens.put(resetToken, user.getCorreo());
        
        // Simular envío de código de validación al correo
        // El código siempre es "StyDrops!" (simulado)
        // En producción, aquí se enviaría un email real con el código
        return new ForgotPasswordResponse(
                "Se ha enviado un código de validación a tu correo electrónico. Por favor, ingresa el código recibido.",
                user.getCorreo(),
                resetToken
        );
    }
    
    @Override
    public void resetPassword(ResetPasswordRequest request) {
        // Validar que el código de validación sea correcto
        if (!"StyDrops!".equals(request.getCodigo())) {
            throw new ResourceNotFoundException("Código de validación incorrecto");
        }
        
        // Verificar que existe un token para este correo
        String correoEnToken = resetTokens.values().stream()
                .filter(c -> c.equals(request.getCorreo()))
                .findFirst()
                .orElse(null);
        
        if (correoEnToken == null) {
            throw new ResourceNotFoundException("No se encontró una solicitud de recuperación para este correo");
        }
        
        // Buscar usuario por correo
        User user = userRepository.findByCorreo(request.getCorreo())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        // Actualizar contraseña
        user.setContraseña(request.getNuevaContraseña());
        userRepository.save(user);
        
        // Eliminar todos los tokens asociados a este correo
        resetTokens.entrySet().removeIf(entry -> entry.getValue().equals(request.getCorreo()));
    }
    
    private UserResponse convertToResponse(User user) {
        Integer largoContraseña = (user.getContraseña() != null) ? user.getContraseña().length() : 0;
        return new UserResponse(
                user.getId(),
                user.getNombre(),
                user.getCorreo(),
                user.getRol(),
                largoContraseña
        );
    }
    
    private User convertToEntity(UserRequest userRequest) {
        User user = new User();
        user.setNombre(userRequest.getNombre());
        user.setCorreo(userRequest.getCorreo());
        user.setContraseña(userRequest.getContraseña());
        user.setRol(userRequest.getRol());
        return user;
    }
}

