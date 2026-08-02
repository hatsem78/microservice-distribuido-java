package product_service.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import product_service.dto.ProductRequest;
import product_service.dto.ProductResponse;
import product_service.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("api/v1/product")
@RequiredArgsConstructor
@RefreshScope
public class ProductController {


    private final ProductService service;

    @Value("${app.maintenance.message:Sistema operativo}")
    private String maintenanceMessage;

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@RequestBody @Valid ProductRequest requestDTO) {
        return service.createProduct(requestDTO);
    }

    @GetMapping
    public List<ProductResponse> getAllProduct(HttpServletResponse response) {
        response.addHeader("X-Maintenance-Message", maintenanceMessage);
        return service.getAllsProduct();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable String id) {
        return service.getProductById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String id) {
        service.deleteProduct(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ProductResponse updateProduct(
            @PathVariable String id,
            @RequestBody @Valid ProductRequest requestDTO
    ) {
        return service.updateProduct(id, requestDTO);

    }
}
