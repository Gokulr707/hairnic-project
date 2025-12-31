
package com.aem.hairnic.core.services.impl;

import com.aem.hairnic.core.services.CartService;
import com.aem.hairnic.core.utils.Constant;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.*;

@Component(service = CartService.class, immediate = true)
public class CartServiceImpl implements CartService {

    private static final String CART_ROOT = "/var/hairnic/cart";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public int addToCart(String sessionId, Map<String, Object> product) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new IllegalArgumentException("sessionId is required");
        }
        if (product == null || product.isEmpty()) {
            throw new IllegalArgumentException("product payload is empty");
        }

        // Robust parsing: accept Number or String
        String id   = str(product.get("id"));
        String name = str(product.get("name"));
        Double price = parseDouble(product.get("price"));
        Integer qty  = parseInt(product.get("qty"), 1);

        if (blank(id) || blank(name) || price == null || price <= 0 || qty == null || qty <= 0) {
            throw new IllegalArgumentException("Invalid id/name/price/qty");
        }

        try (ResourceResolver rr = getServiceResolver()) {
            // Ensure /var/hairnic/cart structure
            Resource varRes = rr.getResource("/var");
            if (varRes == null) throw new PersistenceException("Missing /var");
            Resource hairnic = rr.getResource("/var/hairnic");
            if (hairnic == null) {
                hairnic = rr.create(varRes, "hairnic", singleton("jcr:primaryType", "nt:unstructured"));
            }
            Resource cartRoot = rr.getResource(CART_ROOT);
            if (cartRoot == null) {
                cartRoot = rr.create(hairnic, "cart", singleton("jcr:primaryType", "nt:unstructured"));
            }

            // Ensure session bucket
            Resource userRoot = rr.getResource(CART_ROOT + "/" + sessionId);
            if (userRoot == null) {
                userRoot = rr.create(cartRoot, sessionId, singleton("jcr:primaryType", "nt:unstructured"));
            }

            // Ensure items container
            Resource itemsRes = rr.getResource(userRoot.getPath() + "/items");
            if (itemsRes == null) {
                itemsRes = rr.create(userRoot, "items", singleton("jcr:primaryType", "nt:unstructured"));
            }

            // Upsert item node
            String itemNodeName = "item-" + id.toLowerCase(Locale.ROOT);
            Resource itemRes = itemsRes.getChild(itemNodeName);
            if (itemRes == null) {
                Map<String, Object> itemProps = new HashMap<>();
                itemProps.put("jcr:primaryType", "nt:unstructured");
                itemProps.put("productId", id);
                itemProps.put("name", name);
                itemProps.put("price", price);
                itemProps.put("qty", qty);
                itemRes = rr.create(itemsRes, itemNodeName, itemProps);
            } else {
                ModifiableValueMap mvm = itemRes.adaptTo(ModifiableValueMap.class);
                int existingQty = Optional.ofNullable(mvm.get("qty", Integer.class)).orElse(0);
                mvm.put("productId", id);
                mvm.put("name", name);
                mvm.put("price", price);
                mvm.put("qty", existingQty + qty);
            }

            rr.commit();

            // Compute total quantity
            int totalQty = 0;
            for (Resource child : itemsRes.getChildren()) {
                ValueMap vm = child.getValueMap();
                totalQty += vm.get("qty", 0);
            }

            // Optionally store aggregate on user root
            ModifiableValueMap userMvm = userRoot.adaptTo(ModifiableValueMap.class);
            userMvm.put("countQty", totalQty);
            rr.commit();

            return totalQty;
        } catch (LoginException | PersistenceException e) {
            throw new RuntimeException("Cart persistence failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> getCart(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try (ResourceResolver rr = getServiceResolver()) {
            Resource itemsRes = rr.getResource(CART_ROOT + "/" + sessionId + "/items");
            if (itemsRes == null) return Collections.emptyList();

            List<Map<String, Object>> items = new ArrayList<>();
            for (Resource child : itemsRes.getChildren()) {
                ValueMap vm = child.getValueMap();
                Map<String, Object> item = new HashMap<>();
                item.put("productId", vm.get("productId", String.class));
                item.put("name", vm.get("name", String.class));
                Number priceNum = vm.get("price", Number.class);
                item.put("price", priceNum != null ? priceNum.doubleValue() : null);
                item.put("qty", vm.get("qty", Integer.class));
                items.add(item);
            }
            return items;
        } catch (LoginException e) {
            throw new RuntimeException("Service resolver login failed", e);
        }
    }

    // --- helpers ---
    private ResourceResolver getServiceResolver() throws LoginException {
        Map<String, Object> auth = new HashMap<>();
        // OSGi mapping: com.aem.hairnic.core:cart-writer = hairnic-cart-writer
        auth.put(ResourceResolverFactory.SUBSERVICE, Constant.SYSTEM_USER);
        return resolverFactory.getServiceResourceResolver(auth);
    }

    private static Map<String, Object> singleton(String k, Object v) {
        Map<String, Object> m = new HashMap<>();
        m.put(k, v);
        return m;
    }

    private static String str(Object o) { return o == null ? "" : String.valueOf(o).trim(); }
    private static boolean blank(String s) { return s == null || s.trim().isEmpty(); }

    private static Double parseDouble(Object o) {
        if (o == null) return null;
        if (o instanceof Number) return ((Number) o).doubleValue();
        if (o instanceof String) {
            try { return Double.parseDouble((String) o); } catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    private static Integer parseInt(Object o, int def) {
        if (o == null) return def;
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof String) {
            try { return Integer.parseInt((String) o); } catch (NumberFormatException e) { return null; }
        }
        return null;
    }
}
