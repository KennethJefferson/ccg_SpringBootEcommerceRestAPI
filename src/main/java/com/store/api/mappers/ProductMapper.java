package com.store.api.mappers;

import com.store.api.dtos.ProductDto;
import com.store.api.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Product entity.
 * Converts between Product entities and ProductDto objects.
 *
 * As shown in lesson 29 (Exercise - Building a CRUD API):
 * - toDto: Maps Product entity to ProductDto
 * - toEntity: Maps ProductDto to Product entity (for creating)
 * - update: Updates existing Product with data from ProductDto (lesson 29 technique)
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    /**
     * Maps a Product entity to a ProductDto.
     * Includes category information for convenience.
     *
     * @param product the product entity
     * @return the product DTO
     */
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductDto toDto(Product product);

    /**
     * Maps a list of Product entities to a list of ProductDtos.
     *
     * @param products the list of product entities
     * @return the list of product DTOs
     */
    List<ProductDto> toDtoList(List<Product> products);

    /**
     * Maps a ProductDto back to a Product entity.
     * Note: This won't set the category relationship - that must be done separately.
     *
     * @param productDto the product DTO
     * @return the product entity
     */
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductDto productDto);

    /**
     * Updates an existing Product entity with data from ProductDto.
     *
     * As shown in lesson 29 - Exercise Building a CRUD API:
     * - Use @MappingTarget annotation to update existing entity
     * - Ignore ID field to prevent "identifier was altered" error
     * - Category must be set separately after calling this method
     *
     * @param productDto the DTO containing updated data
     * @param product the product entity to update (annotated with @MappingTarget)
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    void update(ProductDto productDto, @MappingTarget Product product);
}
