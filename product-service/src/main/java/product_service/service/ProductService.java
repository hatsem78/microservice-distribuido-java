package product_service.service;

import product_service.dto.ProductRequest;
import product_service.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest requestDTO);

    List<ProductResponse> getAllsProduct();

    ProductResponse getProductById(String id);

    ProductResponse updateProduct(String id, ProductRequest productRequest);

    void deleteProduct(String id);
}
