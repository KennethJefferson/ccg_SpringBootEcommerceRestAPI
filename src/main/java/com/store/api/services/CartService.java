package com.store.api.services;

import com.store.api.dtos.AddItemToCartRequest;
import com.store.api.dtos.CartDto;
import com.store.api.dtos.CartItemDto;
import com.store.api.dtos.UpdateCartItemRequest;
import com.store.api.entities.Cart;
import com.store.api.entities.CartItem;
import com.store.api.entities.Product;
import com.store.api.exceptions.CartItemNotFoundException;
import com.store.api.exceptions.CartNotFoundException;
import com.store.api.exceptions.ProductNotFoundException;
import com.store.api.mappers.CartMapper;
import com.store.api.repositories.CartRepository;
import com.store.api.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * CartService - Service for cart operations.
 *
 * As demonstrated in lessons 39-43 (Shopping Cart API):
 * - Cart is the Aggregate Root - children (CartItem) modified through parent
 * - Information Expert principle - domain logic in entities (getTotalPrice, addItem, clear)
 * - Cascade operations handled through JPA relationships
 *
 * Key patterns implemented:
 * 1. Create cart with auto-generated UUID
 * 2. Add item to cart (create new or increment quantity)
 * 3. Get cart with items eagerly loaded
 * 4. Update cart item quantity
 * 5. Remove item from cart
 * 6. Clear all items from cart
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    /**
     * Create a new shopping cart.
     *
     * As shown in lesson 39 - Creating a Cart:
     * - Cart ID is a UUID for supporting anonymous carts
     * - UUID is generated at persistence time via @PrePersist
     *
     * @return The created cart as DTO
     */
    @Transactional
    public CartDto createCart() {
        Cart cart = Cart.create();
        cart = cartRepository.save(cart);
        return cartMapper.toDto(cart);
    }

    /**
     * Get a cart by its ID.
     *
     * As shown in lesson 41 - Getting a Cart:
     * - Uses custom query method to fetch cart with items eagerly
     * - Avoids N+1 problem by using JOIN FETCH
     *
     * @param cartId The cart UUID
     * @return The cart as DTO
     * @throws CartNotFoundException if cart not found
     */
    @Transactional(readOnly = true)
    public CartDto getCart(UUID cartId) {
        Cart cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));
        return cartMapper.toDto(cart);
    }

    /**
     * Add a product to the cart.
     *
     * As shown in lesson 40 - Adding a Product to the Cart:
     * - If product already in cart, increment quantity
     * - If not, create new CartItem
     * - Uses Information Expert principle - cart.addItem() handles the logic
     * - Cart is Aggregate Root - CartItem saved through Cart
     *
     * @param cartId  The cart UUID
     * @param request The add item request containing productId and quantity
     * @return The cart item as DTO
     * @throws CartNotFoundException    if cart not found
     * @throws ProductNotFoundException if product not found (bad request, not 404)
     */
    @Transactional
    public CartItemDto addItem(UUID cartId, AddItemToCartRequest request) {
        // Get cart with items (validate cart exists)
        Cart cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));

        // Validate product exists
        // As shown in lesson 40: if product ID is invalid, return bad request
        // because the issue is with the data the client sent
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid product ID: " + request.getProductId()));

        // Use Information Expert principle - delegate to Cart entity
        // Cart knows about its items and how to add them
        int quantity = request.getQuantity() != null ? request.getQuantity() : 1;
        CartItem cartItem = cart.addItem(product, quantity);

        // Save through Aggregate Root (Cart)
        // CascadeType.ALL ensures CartItem is persisted
        cartRepository.save(cart);

        return cartMapper.toCartItemDto(cartItem);
    }

    /**
     * Update the quantity of a cart item.
     *
     * As shown in lesson 42 - Updating a Cart Item:
     * - Find cart item by product ID within the cart
     * - Update quantity directly
     * - If quantity is 0 or less, remove the item
     *
     * @param cartId    The cart UUID
     * @param productId The product ID to update
     * @param request   The update request containing new quantity
     * @return The updated cart item as DTO
     * @throws CartNotFoundException     if cart not found
     * @throws CartItemNotFoundException if product not in cart
     */
    @Transactional
    public CartItemDto updateItem(UUID cartId, Long productId, UpdateCartItemRequest request) {
        // Get cart with items
        Cart cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));

        // Find cart item by product ID
        // As shown in lesson 42: return 404 with specific message
        CartItem cartItem = cart.findItemByProductId(productId)
                .orElseThrow(() -> new CartItemNotFoundException(productId));

        // Update quantity
        int newQuantity = request.getQuantity();
        if (newQuantity <= 0) {
            // Remove item if quantity is 0 or less
            cart.removeItemById(cartItem.getId());
            cartRepository.save(cart);
            // Return the item with quantity 0 to indicate removal
            cartItem.setQuantity(0);
            return cartMapper.toCartItemDto(cartItem);
        } else {
            cartItem.setQuantity(newQuantity);
            cartRepository.save(cart);
            return cartMapper.toCartItemDto(cartItem);
        }
    }

    /**
     * Remove an item from the cart.
     *
     * @param cartId    The cart UUID
     * @param productId The product ID to remove
     * @throws CartNotFoundException     if cart not found
     * @throws CartItemNotFoundException if product not in cart
     */
    @Transactional
    public void removeItem(UUID cartId, Long productId) {
        // Get cart with items
        Cart cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));

        // Verify item exists in cart
        CartItem cartItem = cart.findItemByProductId(productId)
                .orElseThrow(() -> new CartItemNotFoundException(productId));

        // Remove item through Aggregate Root
        cart.removeItemById(cartItem.getId());
        cartRepository.save(cart);
    }

    /**
     * Clear all items from the cart.
     *
     * @param cartId The cart UUID
     * @throws CartNotFoundException if cart not found
     */
    @Transactional
    public void clearCart(UUID cartId) {
        Cart cart = cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));

        // Use domain method to clear items
        cart.clear();
        cartRepository.save(cart);
    }

    /**
     * Get cart entity with items (for internal use, e.g., checkout).
     *
     * @param cartId The cart UUID
     * @return The cart entity
     * @throws CartNotFoundException if cart not found
     */
    @Transactional(readOnly = true)
    public Cart getCartEntity(UUID cartId) {
        return cartRepository.findByIdWithItems(cartId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found"));
    }

    /**
     * Check if a cart exists.
     *
     * @param cartId The cart UUID
     * @return true if cart exists
     */
    @Transactional(readOnly = true)
    public boolean cartExists(UUID cartId) {
        return cartRepository.existsById(cartId);
    }
}
