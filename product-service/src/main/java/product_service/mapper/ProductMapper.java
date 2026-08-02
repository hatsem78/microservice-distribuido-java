package product_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import product_service.dto.ProductRequest;
import product_service.dto.ProductResponse;
import product_service.model.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    // Mapping with differing field names or ignored fields
//    @Mapping(source = "passCode", target = "password")
    @Mapping(target = "id", ignore = true)
    Product toProduct (ProductRequest request);

    ProductResponse toRequestDto(Product product);

    @Mapping(target = "id", ignore = true)
    void updateProduct (ProductRequest productRequest, @MappingTarget Product product);
}
