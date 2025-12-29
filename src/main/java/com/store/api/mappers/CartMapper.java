package com.store.api.mappers;

import com.store.api.dtos.CartDto;
import com.store.api.dtos.CartItemDto;
import com.store.api.dtos.CartProductDto;
import com.store.api.entities.Cart;
import com.store.api.entities.CartItem;
import com.store.api.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Cart and CartItem entities.
 * Converts between Cart/CartItem entities and their DTOs.
 *
 * Uses custom mappings for:
 * - Computing totalPrice from Cart entity method
 * - Computing totalItems from Cart entity method
 * - Mapping nested product information
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartMapper {

    /**
     * Maps a Cart entity to a CartDto.
     * Uses entity methods for computed fields.
     *
     * @param cart the cart entity
     * @return the cart DTO
     */
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    @Mapping(target = "totalItems", expression = "java(cart.getTotalItems())")
    @Mapping(target = "items", source = "items")
    CartDto toDto(Cart cart);

    /**
     * Maps a CartItem entity to a CartItemDto.
     * Includes product details and calculated total price.
     *
     * @param cartItem the cart item entity
     * @return the cart item DTO
     */
    @Mapping(target = "product", source = "product", qualifiedByName = "productToCartProductDto")
    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())")
    CartItemDto toCartItemDto(CartItem cartItem);

    /**
     * Maps a list of CartItem entities to CartItemDtos.
     *
     * @param cartItems the list of cart item entities
     * @return the list of cart item DTOs
     */
    List<CartItemDto> toCartItemDtoList(List<CartItem> cartItems);

    /**
     * Maps a Product entity to a CartProductDto.
     * Compact representation with only essential fields.
     *
     * @param product the product entity
     * @return the cart product DTO
     */
    @Named("productToCartProductDto")
    CartProductDto toCartProductDto(Product product);
}
