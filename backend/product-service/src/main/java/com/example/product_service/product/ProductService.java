package com.example.product_service.product;


import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

@Service
class ProductService {
    private final ProductRepository productRepository;

    ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    PaginationResponse<Product> findALl(Pageable pageable, String search) {
            var data = this.productRepository.findByNameContainingIgnoreCase(search, pageable);
            return PaginationResponse.from(data);
    }

    Product findById(UUID prodId) {
        return this.productRepository.findById(prodId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    Product createProduct(ProductDto productDto) {
        Product product = new Product(productDto.name(), productDto.price(), productDto.qtyInStock());
        return this.productRepository.save(product);
    }

    @Transactional
//    creates a database transaction.
    Product updateProduct(ProductDto productDto, UUID id) {
        Product product = this.findById(id);
        product.setName(productDto.name());
        product.setPrice(productDto.price());
        product.setQtyInStock(productDto.qtyInStock());
        return product;
    }

    Product deleteProduct(UUID id) {
        Product product = this.findById(id);
        this.productRepository.delete(product);
        return product;
    }

    @Transactional
    Product updateQtyInStock(UpdateQuantityDto updateQuantityDto) {
        Product product = this.findById(updateQuantityDto.prodId());
        product.setQtyInStock(updateQuantityDto.quantity());
        return product;
    }
}
