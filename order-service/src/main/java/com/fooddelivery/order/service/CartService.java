package com.fooddelivery.order.service;

import com.fooddelivery.order.dto.Cart;
import com.fooddelivery.order.dto.CartItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CART_PREFIX = "cart:";
    private static final long CART_TIMEOUT = 24; // hours

    public void saveCart(Cart cart) {
        cart.calculateTotal();
        String key = CART_PREFIX + cart.getCartId();
        redisTemplate.opsForValue().set(key, cart, CART_TIMEOUT, TimeUnit.HOURS);
        log.info("Cart saved for user: {}", cart.getCartId());
    }

    public Cart getCart(String cartId) {
        String key = CART_PREFIX + cartId;
        Cart cart = (Cart) redisTemplate.opsForValue().get(key);
        return cart != null ? cart : new Cart(cartId, null, new java.util.ArrayList<>(), java.math.BigDecimal.ZERO);
    }

    public void clearCart(String cartId) {
        String key = CART_PREFIX + cartId;
        redisTemplate.delete(key);
        log.info("Cart cleared for user: {}", cartId);
    }

    public void addItemToCart(String cartId, Long restaurantId, CartItem item) {
        Cart cart = getCart(cartId);

        // If restaurant changes, clear cart (business rule: can only order from one
        // restaurant at a time)
        if (cart.getRestaurantId() != null && !cart.getRestaurantId().equals(restaurantId)) {
            cart = new Cart(cartId, restaurantId, new java.util.ArrayList<>(), java.math.BigDecimal.ZERO);
        }

        cart.setRestaurantId(restaurantId);

        // Update item if exists, otherwise add
        boolean found = false;
        for (CartItem existing : cart.getItems()) {
            if (existing.getMenuItemId().equals(item.getMenuItemId())) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                existing.setSubtotal(existing.getPrice().multiply(new java.math.BigDecimal(existing.getQuantity())));
                found = true;
                break;
            }
        }

        if (!found) {
            item.setSubtotal(item.getPrice().multiply(new java.math.BigDecimal(item.getQuantity())));
            cart.getItems().add(item);
        }

        saveCart(cart);
    }
}
