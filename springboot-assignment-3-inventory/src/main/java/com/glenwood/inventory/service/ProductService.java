package com.glenwood.inventory.service;

import com.glenwood.inventory.dto.ProductRequest;
import com.glenwood.inventory.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse addProduct(ProductRequest request);
    List<ProductResponse> getAllProducts();
    ProductResponse getProductById(Long id);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
    List<ProductResponse> searchByCategory(String category);
    List<ProductResponse> searchByPriceRange(Double minPrice, Double maxPrice);
    List<ProductResponse> getProductsByQuantityLessThan(Integer threshold);
}
