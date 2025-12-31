package com.aem.hairnic.core.servlets;

import com.day.cq.commons.jcr.JcrUtil;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.*;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.jcr.Node;
import javax.jcr.Session;
import javax.servlet.Servlet;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;
import java.util.Map;

@Component(
        service = {Servlet.class},
        property = {
                "sling.servlet.paths=" + "/bin/cart/add",
                "sling.servlet.methods=POST"
        }
)
public class AddToCartServlet extends SlingAllMethodsServlet {

    @Reference
    private ResourceResolverFactory resolverFactory;

    private static final String SERVICE_USER = "hairnic-service-user";
    private static final String CART_PATH = "/var/hairnic/cart";

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        JSONObject result = new JSONObject();
        try (ResourceResolver resolver = getServiceResolver()) {
            if (resolver == null) {
                response.setStatus(500);
                result.put("error", "Could not get service resolver");
                response.getWriter().write(result.toString());
                return;
            }

            Session session = resolver.adaptTo(Session.class);

            // Parse JSON payload
            JSONObject payload = new JSONObject(request.getReader().lines()
                    .reduce("", (acc, line) -> acc + line));

            String id = payload.optString("id");
            String name = payload.optString("name");
            String image = payload.optString("image");
            String link = payload.optString("link");
            double price = payload.optDouble("price");

            // Ensure /var/hairnic/cart exists
            Resource cartRes = resolver.getResource(CART_PATH);
            if (cartRes == null) {
                Node varNode = JcrUtil.createPath(CART_PATH, "sling:Folder", session);
                cartRes = resolver.getResource(CART_PATH);
            }

            String action = payload.optString("action", "add"); // default to add

            // Create or update product node
            String productPath = CART_PATH + "/" + id;
            Node productNode = JcrUtil.createPath(productPath, "nt:unstructured", session);


            if ("add".equalsIgnoreCase(action)) {
                // If already exists, increment count
                long currentCount = productNode.hasProperty("count") ? productNode.getProperty("count").getLong() : 0;
                productNode.setProperty("count", currentCount + 1);

                productNode.setProperty("id", id);
                productNode.setProperty("name", name);
                productNode.setProperty("image", image);
                productNode.setProperty("price", price);
                productNode.setProperty("link", link);
            }else if ("remove".equalsIgnoreCase(action)) {
                long currentCount = productNode.hasProperty("count") ? productNode.getProperty("count").getLong() : 0;
                if (currentCount > 1) {
                    productNode.setProperty("count", currentCount - 1);
                } else {
                    productNode.remove(); // remove product completely if count = 1
                }
            }


            session.save();


                // Count total items in cart
                int totalItems = 0;
                Resource cart = resolver.getResource(CART_PATH);
                if (cart != null) {
                    for (Resource child : cart.getChildren()) {
                        totalItems++;
                    }
                }

                result.put("status", "success");
                result.put("action", action);
                result.put("productCount", productNode.getProperty("count").getLong());
                result.put("cartItems", totalItems);
                PrintWriter out = response.getWriter();
                out.write(result.toString());

        } catch (Exception e) {
            response.setStatus(500);
            try {
                result.put("error", e.getMessage());
            } catch (JSONException ex) {
                throw new RuntimeException(ex);
            }
            response.getWriter().write(result.toString());
        }
    }

    private ResourceResolver getServiceResolver() {
        try {
            Map<String, Object> authInfo =
                    Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "hairnic-service-user");
            return resolverFactory.getServiceResourceResolver(authInfo);
        } catch (LoginException e) {
            return null;
        }
    }
}
