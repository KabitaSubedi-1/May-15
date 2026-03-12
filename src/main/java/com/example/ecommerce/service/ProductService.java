package com.example.ecommerce.service;

import com.example.ecommerce.dto.PagedResponse;
import com.example.ecommerce.dto.product.ProductRequest;
import com.example.ecommerce.dto.product.ProductResponse;
import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    PagedResponse<ProductResponse> getProducts(int page, int size, String sortBy, String sortDir,
                                               String keyword, Long categoryId, BigDecimal minPrice,
                                               BigDecimal maxPrice);

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    List<ProductResponse> searchProducts(String keyword);
}
