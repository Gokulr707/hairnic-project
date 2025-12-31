
package com.aem.hairnic.core.servlets;

import com.aem.hairnic.core.services.CartService;
import com.google.gson.Gson;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Component(
        service = Servlet.class,
        property = {
                ServletResolverConstants.SLING_SERVLET_PATHS + "=/bin/cart/view",
                ServletResolverConstants.SLING_SERVLET_METHODS + "=GET"
        }
)
public class CartViewServlet extends SlingAllMethodsServlet {

    @Reference
    private CartService cartService;

    private static final Gson GSON = new Gson();

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String sessionKey = Optional.ofNullable(request.getRemoteUser())
                .filter(u -> !u.isEmpty())
                .orElse("anonymous-" + request.getSession().getId());

        try {
            List<Map<String, Object>> items = cartService.getCart(sessionKey);

            int countItems = items.size();
            int countQty = items.stream()
                    .map(m -> (Number) m.getOrDefault("qty", 0))
                    .mapToInt(Number::intValue)
                    .sum();

            Map<String, Object> payload = new HashMap<>();
            payload.put("countItems", countItems);
            payload.put("countQty", countQty);
            payload.put("items", items);

            response.setStatus(SlingHttpServletResponse.SC_OK);
            response.getWriter().write(GSON.toJson(payload));
        } catch (RuntimeException e) {
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Server error\"}");
        }
    }
}