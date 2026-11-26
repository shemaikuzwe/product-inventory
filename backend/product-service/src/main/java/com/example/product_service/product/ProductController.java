package com.example.product_service.product;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
class ProductController {
    private final ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping()
    List<Product> findAll() {
        return this.productService.findALl();
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    Product createProduct(@RequestBody ProductDto productDto) {
        return this.productService.createProduct(productDto);
    }

    @PutMapping("/{prodId}")
    Product updateProduct(@PathVariable UUID prodId, @RequestBody ProductDto productDto) {
        return this.productService.updateProduct(productDto, prodId);
    }

    @DeleteMapping("/{prodId}")
    Product deleteProduct(@PathVariable UUID prodId) {
        return this.productService.deleteProduct(prodId);
    }

    @PatchMapping("/stock")
    Product updateQuantityStock(@RequestBody UpdateQuantityDto updateQuantityDto) {
        return this.productService.updateQtyInStock(updateQuantityDto);
    }

}
