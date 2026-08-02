package product_service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import product_service.dto.ProductRequest;
import product_service.dto.ProductResponse;
import product_service.exception.ResourceNotFoundException;
import product_service.mapper.ProductMapper;
import product_service.model.Product;
import product_service.repository.ProductRepository;
import product_service.service.ProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    private final ProductMapper mapper;

    @Override
    public ProductResponse createProduct(ProductRequest requestDTO) {
        Product product = mapper.toProduct(requestDTO);
        Product saveProduct = repository.save(product);
        log.info("Producto {} guardado", saveProduct.getName());
        return mapper.toRequestDto(saveProduct);
    }

    @Override
    public List<ProductResponse> getAllsProduct() {

        return repository.findAll()
                .stream()
                .map(mapper::toRequestDto)
                .toList();
    }

    @Override
    public ProductResponse getProductById(String id) {
        Product product = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto", "id", id)
        );
        return mapper.toRequestDto(product);
    }

    @Override
    public ProductResponse updateProduct(String id, ProductRequest productRequest) {
        Product product = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto", "id", id)
        );

        mapper.updateProduct(productRequest, product);
        Product updateProduct = repository.save(product);
        log.info("Producto {} updateProduct", updateProduct.getName());
        return mapper.toRequestDto(updateProduct);
    }

    @Override
    public void deleteProduct(String id) {

        if (!repository.existsById(id)) {
            throw  new ResourceNotFoundException("Producto", "id", id);
        }
        repository.deleteById(id);
        log.info("Producto con id{} eliminado", id);
    }
}
