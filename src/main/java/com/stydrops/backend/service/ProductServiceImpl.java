package com.stydrops.backend.service;

import com.stydrops.backend.dto.ProductRequest;
import com.stydrops.backend.dto.ProductResponse;
import com.stydrops.backend.entity.Product;
import com.stydrops.backend.exception.ResourceNotFoundException;
import com.stydrops.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {
    
    private final ProductRepository productRepository;
    
    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
        return convertToResponse(product);
    }
    
    @Override
    @SuppressWarnings("null")
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = convertToEntity(productRequest);
        Product savedProduct = productRepository.save(product);
        return convertToResponse(savedProduct);
    }
    
    @Override
    @SuppressWarnings("null")
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
        
        product.setNombre(productRequest.getNombre());
        product.setDescripcion(productRequest.getDescripcion());
        product.setPrecio(productRequest.getPrecio());
        product.setImagen(productRequest.getImagen());
        
        Product updatedProduct = productRepository.save(product);
        return convertToResponse(updatedProduct);
    }
    
    @Override
    @SuppressWarnings("null")
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto", id);
        }
        productRepository.deleteById(id);
    }
    
    private ProductResponse convertToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getNombre(),
                product.getDescripcion(),
                product.getPrecio(),
                product.getImagen()
        );
    }
    
    private Product convertToEntity(ProductRequest productRequest) {
        Product product = new Product();
        product.setNombre(productRequest.getNombre());
        product.setDescripcion(productRequest.getDescripcion());
        product.setPrecio(productRequest.getPrecio());
        product.setImagen(productRequest.getImagen());
        return product;
    }
}

