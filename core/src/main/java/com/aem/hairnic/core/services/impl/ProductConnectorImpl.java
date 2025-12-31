package com.aem.hairnic.core.services.impl;

import com.aem.hairnic.core.models.pojo.ProductItem;
import com.aem.hairnic.core.services.ProductConnector;
import com.day.cq.dam.api.Asset;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Base64;

@Component(service = ProductConnector.class, immediate = true)
public class ProductConnectorImpl implements ProductConnector {

    @Reference
    private ResourceResolverFactory resolverFactory;

    private static final String PRODUCT_DAM_PATH = "/content/dam/hairnic/product/products.json";
    private static final String PRODUCT_LOCAL_PATH = "C:\\project\\products.json";
    private static final String PRODUCT_URL_PATH  = "http://localhost:4502/bin/hairnic/productlist";
    private static final String CSRF_URL_PATH = "http://localhost:4502/libs/granite/csrf/token.json";
    private static final String USERNAME = "admin";   // replace with your AEM username
    private static final String PASSWORD = "admin";   // replace with your AEM password


    private final Gson gson = new Gson();
    /**
     * Reads products.json from DAM and converts to List<Product>
     */
    public List<ProductItem> getProducts(String text) throws LoginException {
        switch (text) {
            case "dam":
                return getProductsByDam();
                case "local":
                return getProductsByLocal();
            case "url":
                return  getProductsByURL();
        }
        return Collections.emptyList();
    }
    /**
     * Filter only active products (status=true)
     */
    public List<ProductItem> getActiveProducts(String source) throws LoginException {
        return getProducts(source).stream()
                .filter(ProductItem::isStatus)
                .collect(Collectors.toList());
    }

    public List<ProductItem> getProductsByDam() throws LoginException {
        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(
                Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, "hairnic-service-user"))) {

            Resource jsonRes = resolver.getResource(PRODUCT_DAM_PATH);
            if (jsonRes != null) {
                Asset asset = jsonRes.adaptTo(Asset.class);
                if (asset != null) {
                    InputStream is = asset.getOriginal().getStream();
                    //local
                    if (is != null) {
                        ProductItem[] productsArray = gson.fromJson(new InputStreamReader(is), ProductItem[].class);
                        return Arrays.asList(productsArray);

                    }
                }
            }
        }
        return Collections.emptyList();
    }

    private List<ProductItem> getProductsByLocal() {
        try  (Reader reader = new FileReader(PRODUCT_LOCAL_PATH)){
            ProductItem[] productsArray = gson.fromJson(reader, ProductItem[].class);
            return Arrays.asList(productsArray);
        }catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }

    private String getCsrfToken() {
        try {
            URL tokenUrl = new URL(CSRF_URL_PATH);
            HttpURLConnection tokenConn = (HttpURLConnection) tokenUrl.openConnection();
            tokenConn.setRequestMethod("GET");
            tokenConn.setConnectTimeout(5000);
            tokenConn.setReadTimeout(5000);

            // Add Basic Auth
            String auth = Base64.getEncoder().encodeToString((USERNAME + ":" + PASSWORD).getBytes());
            tokenConn.setRequestProperty("Authorization", "Basic " + auth);

            if (tokenConn.getResponseCode() == 200) {
                try (InputStreamReader reader = new InputStreamReader(tokenConn.getInputStream())) {
                    JsonElement element = gson.fromJson(reader, JsonElement.class);
                    if (element.isJsonObject()) {
                        JsonObject tokenJson = element.getAsJsonObject();
                        if (tokenJson.has("token")) {
                            return tokenJson.get("token").getAsString();
                        }
                    }
                }
            } else {
                System.err.println("Failed to fetch CSRF token. Response code: " + tokenConn.getResponseCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ProductItem> getProductsByURL() {
        try {
            // Step 1: Get CSRF token
            String csrfToken = getCsrfToken();
            System.out.println("CSRF Token: " + csrfToken);

            // Step 2: Call product API
            URL url = new URL(PRODUCT_URL_PATH);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            // Add Basic Auth
            String auth = Base64.getEncoder().encodeToString((USERNAME + ":" + PASSWORD).getBytes());
            conn.setRequestProperty("Authorization", "Basic " + auth);

            // Add CSRF token header if available
            if (csrfToken != null) {
                conn.setRequestProperty("CSRF-Token", csrfToken);
            }

            if (conn.getResponseCode() == 200) {
                try (InputStreamReader reader = new InputStreamReader(conn.getInputStream())) {
                    ProductItem[] productsArray = gson.fromJson(reader, ProductItem[].class);
                    return Arrays.asList(productsArray);
                }
            } else {
                System.err.println("Failed to fetch products. Response code: " + conn.getResponseCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }





}
