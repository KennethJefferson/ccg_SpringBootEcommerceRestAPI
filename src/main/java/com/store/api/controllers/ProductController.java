package com.store.api.controllers;

import com.store.api.dtos.ProductDto;
import com.store.api.entities.Category;
import com.store.api.entities.Product;
import com.store.api.mappers.ProductMapper;
import com.store.api.repositories.CategoryRepository;
import com.store.api.repositories.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Set;

/**
 * REST Controller for Product operations.
 *
 * As demonstrated in lessons 22, 25-27, and 29:
 * - Lesson 22 (Exercise): GET endpoints for products with optional filters
 * - Lesson 25: Creating resources with POST and returning 201 status
 * - Lesson 26: Updating resources with PUT
 * - Lesson 27: Deleting resources with DELETE
 * - Lesson 29 (Exercise): Complete CRUD implementation for products
 *
 * Uses EntityGraph or JOIN FETCH to optimize queries and avoid N+1 problem.
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    /**
     * Valid fields for sorting products.
     */
    private static final Set<String> VALID_SORT_FIELDS = Set.of("name", "price", "createdAt");

    /**
     * Get all products with optional category filtering and sorting.
     *
     * As shown in lesson 22:
     * - Uses optional query parameter "categoryId" for filtering
     * - If categoryId is not provided, returns all products
     * - Uses @EntityGraph to optimize category fetching (avoid N+1)
     *
     * @param categoryId Optional category ID for filtering
     * @param sortBy Optional sort field (name, price, createdAt)
     * @return List of product DTOs
     */
    @GetMapping
    public List<ProductDto> getAllProducts(
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "sort", required = false, defaultValue = "") String sortBy) {

        // Validate sort parameter
        if (!VALID_SORT_FIELDS.contains(sortBy)) {
            sortBy = "name";
        }

        List<Product> products;

        if (categoryId != null) {
            // Filter by category - lesson 22 shows using findByCategoryId
            products = productRepository.findByCategoryId(categoryId);
        } else {
            // Fetch all products with sorting
            products = productRepository.findAll(Sort.by(sortBy));
        }

        // Map to DTOs using method reference (lesson 19)
        return products.stream()
                .map(productMapper::toDto)
                .toList();
    }

    /**
     * Get active products only with optional category filter.
     *
     * @param categoryId Optional category ID for filtering
     * @return List of active product DTOs
     */
    @GetMapping("/active")
    public List<ProductDto> getActiveProducts(
            @RequestParam(name = "categoryId", required = false) Long categoryId) {

        List<Product> products;

        if (categoryId != null) {
            products = productRepository.findByCategoryIdAndIsActiveTrue(categoryId);
        } else {
            products = productRepository.findByIsActiveTrue();
        }

        return products.stream()
                .map(productMapper::toDto)
                .toList();
    }

    /**
     * Get a single product by ID.
     *
     * As shown in lesson 22:
     * - Returns the product DTO if found
     * - Returns 404 Not Found if product does not exist
     *
     * @param id Product ID from path variable
     * @return Product DTO or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable("id") Long id) {
        return productRepository.findById(id)
                .map(product -> ResponseEntity.ok(productMapper.toDto(product)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Search products by name.
     *
     * @param name Search term for product name
     * @return List of matching product DTOs
     */
    @GetMapping("/search")
    public List<ProductDto> searchProducts(
            @RequestParam(name = "name") String name) {

        // Use the repository search method
        return productRepository.searchByName(name, null)
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    /**
     * Create a new product.
     *
     * As shown in lesson 29 (Exercise - Building a CRUD API):
     * - Receive ProductDto in request body
     * - Validate category exists (return 400 if not)
     * - Map DTO to entity and set category separately
     * - Save to database
     * - Return 201 Created with location header
     *
     * Note: After saving, we set the ID in the DTO and return it
     * (no need to map back since DTO has all required fields)
     *
     * @param productDto Product data from request body
     * @param uriBuilder For building the location URI
     * @return Created product DTO with 201 status
     */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @Valid @RequestBody ProductDto productDto,
            UriComponentsBuilder uriBuilder) {

        // Fetch category - return 400 if not found
        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElse(null);

        if (category == null) {
            return ResponseEntity.badRequest().build();
        }

        // Map DTO to entity
        Product product = productMapper.toEntity(productDto);

        // Set category separately (mapper ignores it)
        product.setCategory(category);

        // Save to database - ID will be generated
        product = productRepository.save(product);

        // Set the generated ID in the DTO
        productDto.setId(product.getId());

        // Build location URI for the created resource
        URI location = uriBuilder
                .path("/products/{id}")
                .buildAndExpand(product.getId())
                .toUri();

        // Return 201 Created with location header and body
        return ResponseEntity.created(location).body(productDto);
    }

    /**
     * Update an existing product.
     *
     * As shown in lesson 29 (Exercise - Building a CRUD API):
     * - Use PUT method for updating resources
     * - Validate that product exists (return 404 if not)
     * - Validate that category exists (return 400 if not)
     * - Use mapper update method with @MappingTarget
     * - Set category separately after mapping
     * - ID is ignored in mapping to prevent "identifier was altered" error
     *
     * @param id Product ID from path variable
     * @param productDto Updated product data
     * @return Updated product DTO or 404/400 if error
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProductDto productDto) {

        // Fetch category first - return 400 if not found
        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElse(null);

        if (category == null) {
            return ResponseEntity.badRequest().build();
        }

        // Fetch product - return 404 if not found
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        // Update entity with DTO data (ignores ID to prevent hibernate error)
        productMapper.update(productDto, product);

        // Set category separately (after mapping)
        product.setCategory(category);

        // Save updated entity
        product = productRepository.save(product);

        // Set ID in DTO for response
        productDto.setId(product.getId());

        return ResponseEntity.ok(productDto);
    }

    /**
     * Delete a product.
     *
     * As shown in lesson 27 (Deleting Resources) and lesson 29:
     * - Use DELETE method
     * - Check if product exists (return 404 if not)
     * - Delete from database
     * - Return 204 No Content
     *
     * @param id Product ID from path variable
     * @return 204 No Content if successful, 404 if not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        // Check if product exists
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        // Delete from database
        productRepository.delete(product);

        // Return 204 No Content
        return ResponseEntity.noContent().build();
    }
}
