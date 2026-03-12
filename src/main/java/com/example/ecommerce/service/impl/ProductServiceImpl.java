package com.example.ecommerce.service.impl;

import com.example.ecommerce.dto.PagedResponse;
import com.example.ecommerce.dto.product.ProductRequest;
import com.example.ecommerce.dto.product.ProductResponse;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.util.EntityMapper;
import com.example.ecommerce.util.ProductSpecification;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final EntityMapper entityMapper;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository,
                              EntityMapper entityMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        validateStock(request.getStockQuantity());
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("Product SKU already exists");
        }

        Category category = getCategory(request.getCategoryId());
        Product product = buildProduct(new Product(), request, category);
        return entityMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    public PagedResponse<ProductResponse> getProducts(int page, int size, String sortBy, String sortDir,
                                                      String keyword, Long categoryId, BigDecimal minPrice,
                                                      BigDecimal maxPrice) {
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> result = productRepository.findAll(
                ProductSpecification.withFilters(keyword, categoryId, minPrice, maxPrice),
                pageable
        );
        return entityMapper.toPagedProductResponse(result);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        return entityMapper.toProductResponse(getProductEntity(id));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        validateStock(request.getStockQuantity());
        Product product = getProductEntity(id);
        productRepository.findBySku(request.getSku())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Product SKU already exists");
                });
        Category category = getCategory(request.getCategoryId());
        Product updated = buildProduct(product, request, category);
        return entityMapper.toProductResponse(productRepository.save(updated));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        productRepository.delete(getProductEntity(id));
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream().map(entityMapper::toProductResponse).toList();
    }

    @Override
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.findAll(ProductSpecification.withFilters(keyword, null, null, null))
                .stream()
                .map(entityMapper::toProductResponse)
                .toList();
    }

    private Product buildProduct(Product product, ProductRequest request, Category category) {
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setActive(Boolean.TRUE.equals(request.getActive()));
        product.setCategory(category);
        return product;
    }

    private Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    private Product getProductEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private void validateStock(Integer stockQuantity) {
        if (stockQuantity < 0) {
            throw new BadRequestException("Stock quantity cannot be negative");
        }
    }
}
