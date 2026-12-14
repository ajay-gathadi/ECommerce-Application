package com.gathadi.ajay.ecommerce.service;

import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductRequest;
import com.gathadi.ajay.ecommerce.dataTransferObjects.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
    ProductRequest addProduct(ProductRequest productRequest, Long category);

    ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductResponse getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductResponse searchProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    ProductRequest updateProduct(ProductRequest productRequest, Long productId);

    ProductRequest deleteProduct(Long productId);

    ProductRequest patchProduct(ProductRequest productRequest, Long productId);

    ProductRequest updateProductImage(Long productId, MultipartFile image) throws IOException;
}
