package com.store.api.mappers;

import com.store.api.dtos.OrderDto;
import com.store.api.dtos.OrderItemDto;
import com.store.api.dtos.OrderProductDto;
import com.store.api.entities.Order;
import com.store.api.entities.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * MapStruct mapper for Order and OrderItem entities.
 * Converts between Order/OrderItem entities and their DTOs.
 *
 * Uses custom mappings for:
 * - Converting OrderStatus enum to string
 * - Computing totalItems from Order entity method
 * - Mapping order items with product snapshots
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    /**
     * Maps an Order entity to an OrderDto.
     * Uses entity methods for computed fields and converts status to string.
     *
     * @param order the order entity
     * @return the order DTO
     */
    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    @Mapping(target = "totalPrice", source = "totalAmount")
    @Mapping(target = "totalItems", expression = "java(order.getTotalItems())")
    @Mapping(target = "items", source = "items", qualifiedByName = "orderItemsToDto")
    @Mapping(target = "paymentIntentId", source = "stripePaymentIntentId")
    OrderDto toDto(Order order);

    /**
     * Maps a list of Order entities to OrderDtos.
     *
     * @param orders the list of order entities
     * @return the list of order DTOs
     */
    List<OrderDto> toDtoList(List<Order> orders);

    /**
     * Maps an OrderItem entity to an OrderItemDto.
     * Uses snapshot product information stored in the order item.
     *
     * @param orderItem the order item entity
     * @return the order item DTO
     */
    @Named("orderItemToDto")
    @Mapping(target = "product", source = ".", qualifiedByName = "orderItemToProductDto")
    @Mapping(target = "unitPrice", source = "productPrice")
    @Mapping(target = "totalPrice", source = "subtotal")
    OrderItemDto toOrderItemDto(OrderItem orderItem);

    /**
     * Maps a list of OrderItem entities to OrderItemDtos.
     *
     * @param orderItems the list of order item entities
     * @return the list of order item DTOs
     */
    @Named("orderItemsToDto")
    List<OrderItemDto> toOrderItemDtoList(List<OrderItem> orderItems);

    /**
     * Creates an OrderProductDto from an OrderItem.
     * Uses the snapshot data stored in the order item.
     *
     * @param orderItem the order item entity
     * @return the order product DTO
     */
    @Named("orderItemToProductDto")
    default OrderProductDto toOrderProductDto(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        OrderProductDto dto = new OrderProductDto();
        dto.setId(orderItem.getProductId());
        dto.setName(orderItem.getProductName());
        dto.setPrice(orderItem.getProductPrice());
        return dto;
    }
}
