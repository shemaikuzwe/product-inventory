package com.example.product_service.product;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
class ProductController {
    private final ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping()
    PaginationResponse<Product> findAll(
            @PageableDefault(size = 10,  sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable,
            @RequestParam(defaultValue = "") String search
    ) {
        return this.productService.findALl(pageable,search);
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    Product createProduct(@RequestBody ProductDto productDto) {
        return this.productService.createProduct(productDto);
    }

    @GetMapping("/{prodId}")
    Product getProduct(@PathVariable UUID prodId) {
        return this.productService.findById(prodId);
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
