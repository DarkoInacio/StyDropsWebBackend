package com.stydrops.backend.service;

import com.stydrops.backend.dto.ProductRequest;
import com.stydrops.backend.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    
    List<ProductResponse> getAllProducts();
    
    ProductResponse getProductById(Long id);
    
    ProductResponse createProduct(ProductRequest productRequest);
    
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    
    void deleteProduct(Long id);
}

