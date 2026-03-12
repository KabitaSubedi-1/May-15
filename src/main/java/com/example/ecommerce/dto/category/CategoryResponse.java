package com.example.ecommerce.dto.category;

public class CategoryResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final long productCount;

    public CategoryResponse(Long id, String name, String description, long productCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.productCount = productCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getProductCount() {
        return productCount;
    }
}
