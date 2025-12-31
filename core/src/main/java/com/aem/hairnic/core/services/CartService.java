
package com.aem.hairnic.core.services;

import java.util.List;
import java.util.Map;

public interface CartService {
    /**
     * Adds or updates a product in the cart for the given sessionId.
     * Expects product map with keys: id (String), name (String), price (Number/String), qty (Number/String, optional).
     * Returns the total quantity in the cart (sum of all item qty) after the operation.
     */
    int addToCart(String sessionId, Map<String, Object> product);

    /**
     * Returns the list of cart items for the given sessionId.
     * Each item Map contains: productId (String), name (String), price (Double), qty (Integer).
     */
    List<Map<String, Object>> getCart(String sessionId);
}
