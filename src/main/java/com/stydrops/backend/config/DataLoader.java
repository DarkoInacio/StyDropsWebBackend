package com.stydrops.backend.config;

import com.stydrops.backend.entity.Product;
import com.stydrops.backend.entity.User;
import com.stydrops.backend.repository.ProductRepository;
import com.stydrops.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    @Override
    public void run(String... args) {
        // Cargar usuarios si no existen
        if (userRepository.count() == 0) {
            loadInitialUsers();
        }
        // Cargar productos si no existen
        if (productRepository.count() == 0) {
            loadInitialProducts();
        }
        // Actualizar precios de productos existentes
        updateProductPrices();
    }
    
    private void loadInitialUsers() {
        // Crear usuarios iniciales
        User admin = new User();
        admin.setNombre("Admin");
        admin.setCorreo("admin@stydrops.com");
        admin.setContraseña("Admin123!");
        admin.setRol(User.Role.ADMIN);
        userRepository.save(admin);
        
        User cliente = new User();
        cliente.setNombre("Cliente Test");
        cliente.setCorreo("cliente@test.com");
        cliente.setContraseña("Cliente123!");
        cliente.setRol(User.Role.CLIENTE);
        userRepository.save(cliente);
    }
    
    private void loadInitialProducts() {
        // Crear productos iniciales
        createOrUpdateProduct("Air Max 1", "Zapatillas deportivas clásicas con tecnología Air Max", 99990.0, "/src/images/air1.jpeg");
        createOrUpdateProduct("Corteiz Collection", "Ropa urbana de alta calidad con diseño exclusivo", 49990.0, "/src/images/corteiz.jpeg");
        createOrUpdateProduct("Nike Dunk", "Zapatillas icónicas de baloncesto con diseño clásico", 119990.0, "/src/images/dunk.jpeg");
    }
    
    private void updateProductPrices() {
        // Actualizar precios de productos específicos si existen
        updateProductPrice("Air Max 1", 99990.0);
        updateProductPrice("Corteiz Collection", 49990.0);
        updateProductPrice("Nike Dunk", 119990.0);
    }
    
    private void createOrUpdateProduct(String nombre, String descripcion, Double precio, String imagen) {
        Optional<Product> existingProduct = productRepository.findAll().stream()
                .filter(p -> p.getNombre().equals(nombre))
                .findFirst();
        
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setDescripcion(descripcion);
            product.setPrecio(precio);
            product.setImagen(imagen);
            productRepository.save(product);
        } else {
            Product product = new Product();
            product.setNombre(nombre);
            product.setDescripcion(descripcion);
            product.setPrecio(precio);
            product.setImagen(imagen);
            productRepository.save(product);
        }
    }
    
    private void updateProductPrice(String nombre, Double nuevoPrecio) {
        // Solo actualizar si el producto existe
        if (productRepository.count() > 0) {
            productRepository.findAll().stream()
                    .filter(p -> p.getNombre().equals(nombre))
                    .findFirst()
                    .ifPresent(product -> {
                        product.setPrecio(nuevoPrecio);
                        productRepository.save(product);
                    });
        }
    }
}

